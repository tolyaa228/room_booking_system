package org.acme.room.query;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.room.Status;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class RoomQueryResource {

    @Inject
    RoomQueryHandler queryHandler;

    @GET
    public Response getRooms(@QueryParam("status") Status status) {
        return Response.ok(queryHandler.getRooms(status)).build();
    }

    @GET
    @Path("/{id}")
    public Response getRoom(@PathParam("id") Long id) {
        RoomView room = queryHandler.getRoomById(id);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(room).build();
    }
}
