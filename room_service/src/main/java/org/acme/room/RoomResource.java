package org.acme.room;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.lra.annotation.Compensate;
import org.eclipse.microprofile.lra.annotation.Complete;
import org.eclipse.microprofile.lra.annotation.ws.rs.LRA;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class RoomResource {

    @Inject
    RoomRepository repository;

    @GET
    public Response getRooms() {
        return Response.ok(repository.listAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response getRoom(@PathParam("id") Long id) {
        Room room = repository.findById(id);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(room).build();
    }

    @POST
    @Transactional
    public Response create(Room room) {
        room.setStatus(Status.AVAILABLE);
        repository.persist(room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    @PUT
    @Path("/{id}/reserve")
    @LRA(value = LRA.Type.MANDATORY, end = false, cancelOn = {}, cancelOnFamily = {})
    @Transactional
    public Response reserveRoom(@PathParam("id") Long id, @HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        Room room = repository.findById(id);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .type(MediaType.TEXT_PLAIN)
                    .entity("Комната не найдена").build();
        }
        if (Status.RESERVED.equals(room.getStatus())) {
            return Response.status(Response.Status.CONFLICT)
                    .type(MediaType.TEXT_PLAIN)
                    .entity("Комната забронирована").build();
        }
        System.out.println("Начато резервирование комнаты. lraId: " + lraId);
        room.setLraId(lraId);
        room.setStatus(Status.RESERVED);
        return Response.ok().build();
    }

    @PUT
    @Path("/compensate")
    @Compensate
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    @Transactional
    public Response cancelReservation(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        System.out.println("Отмена резервирования комнаты. lraId: " + lraId);
        Room room = repository.find("lraId", lraId).firstResult();
        if (room != null) {
            room.setStatus(Status.AVAILABLE);
            room.setLraId(null);
        }
        return Response.ok("Compensated").build();
    }

    @PUT
    @Path("/complete")
    @Complete
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    @Transactional
    public Response completeReservation(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        System.out.println("Закончено резервирование комнаты. lraId: " + lraId);
        Room room = repository.find("lraId", lraId).firstResult();
        if (room != null) {
            room.setLraId(null);
        }
        return Response.ok("Completed").build();
    }
}
