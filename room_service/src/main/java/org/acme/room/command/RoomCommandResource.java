package org.acme.room.command;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.room.query.RoomView;
import org.eclipse.microprofile.lra.annotation.Compensate;
import org.eclipse.microprofile.lra.annotation.Complete;
import org.eclipse.microprofile.lra.annotation.ws.rs.LRA;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class RoomCommandResource {

    @Inject
    RoomCommandHandler commandHandler;

    @POST
    public Response create(CreateRoomCommand command) {
        RoomView created = commandHandler.createRoom(command);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}/reserve")
    @LRA(value = LRA.Type.MANDATORY, end = false, cancelOn = {}, cancelOnFamily = {})
    public Response reserveRoom(@PathParam("id") Long id,
                                @HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        return commandHandler.reserveRoom(id, lraId);
    }

    @PUT
    @Path("/compensate")
    @Compensate
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    public Response cancelReservation(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        commandHandler.cancelReservation(lraId);
        return Response.ok("Compensated").build();
    }

    @PUT
    @Path("/complete")
    @Complete
    @Consumes(MediaType.WILDCARD)
    @Produces(MediaType.TEXT_PLAIN)
    public Response completeReservation(@HeaderParam(LRA.LRA_HTTP_CONTEXT_HEADER) String lraId) {
        commandHandler.completeReservation(lraId);
        return Response.ok("Completed").build();
    }
}
