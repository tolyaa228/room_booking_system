package org.acme.booking;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.lra.annotation.Compensate;
import org.eclipse.microprofile.lra.annotation.Complete;
import org.eclipse.microprofile.lra.annotation.ws.rs.LRA;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.temporal.ChronoUnit;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class BookingResource {

    @Inject
    BookingRepository repository;

    @RestClient
    RoomClient roomClient;

    @GET
    public Response getBookings() {
        return Response.ok(repository.listAll()).build();
    }

    @POST
    @LRA(
            value = LRA.Type.REQUIRES_NEW,
            cancelOn = {Response.Status.INTERNAL_SERVER_ERROR},
            cancelOnFamily = {
                    Response.Status.Family.SERVER_ERROR,
                    Response.Status.Family.CLIENT_ERROR
            }
    )
    @Transactional
    public Response create(Booking booking, @HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        RoomDTO room = roomClient.getRoomById(booking.getRoomId());
        if ("UNAVAILABLE".equals(room.getStatus())) {
            throw new WebApplicationException(
                    Response.status(Response.Status.SERVICE_UNAVAILABLE)
                            .type(MediaType.TEXT_PLAIN)
                            .entity("Сервис комнат не доступен")
                            .build()
            );
        }
        try (Response response = roomClient.reserveRoom(booking.getRoomId())) {
            if (response.getStatus() >= 400) {
                String msg = response.hasEntity()
                        ? response.readEntity(String.class)
                        : "Не удалось зарезервировать комнату";
                throw new WebApplicationException(
                        Response.status(response.getStatus())
                                .type(MediaType.TEXT_PLAIN)
                                .entity(msg)
                                .build()
                );
            }
        }
        if (booking.getUserId() != null && booking.getUserId().equals(999L)) {
            throw new WebApplicationException(
                    Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .type(MediaType.TEXT_PLAIN)
                            .entity("Ошибка")
                            .build()
            );
        }
        long days = ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut());
        booking.setTotalPrice(days * room.getPricePerNight());
        booking.setLraId(lraId);
        repository.persist(booking);
        return Response.status(Response.Status.CREATED).entity(booking).build();
    }

    @PUT
    @Path("/compensate")
    @Transactional
    @Compensate
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    public Response compensateBooking(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        System.out.println("Компенсация бронирования. lraId: " + lraId);
        if (lraId != null) {
            repository.delete("lraId", lraId);
        }
        return Response.ok("Compensated").build();
    }

    @PUT
    @Path("/complete")
    @Complete
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    public Response completeBooking(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        System.out.println("Бронирование завершено. lraId: " + lraId);
        return Response.ok("Completed").build();
    }
}