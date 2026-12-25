package org.acme.booking.command;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.booking.query.BookingView;
import org.eclipse.microprofile.lra.annotation.Compensate;
import org.eclipse.microprofile.lra.annotation.Complete;
import org.eclipse.microprofile.lra.annotation.ws.rs.LRA;

import java.time.temporal.ChronoUnit;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class BookingCommandResource {

    @Inject
    BookingCommandHandler commandHandler;

    @POST
    @LRA(
            value = LRA.Type.REQUIRES_NEW,
            timeLimit = 60,
            timeUnit = ChronoUnit.SECONDS,
            cancelOn = {Response.Status.INTERNAL_SERVER_ERROR},
            cancelOnFamily = {
                    Response.Status.Family.SERVER_ERROR,
                    Response.Status.Family.CLIENT_ERROR
            }
    )
    public Response create(CreateBookingCommand command,
                           @HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        BookingView created = commandHandler.createBooking(command, lraId);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/compensate")
    @Compensate
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    public Response compensateBooking(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        commandHandler.compensateBooking(lraId);
        return Response.ok("Compensated").build();
    }

    @PUT
    @Path("/complete")
    @Complete
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    public Response completeBooking(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        commandHandler.completeBooking(lraId);
        return Response.ok("Completed").build();
    }
}
