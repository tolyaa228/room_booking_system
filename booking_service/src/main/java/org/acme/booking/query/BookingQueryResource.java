package org.acme.booking.query;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class BookingQueryResource {

    @Inject
    BookingQueryHandler queryHandler;

    @GET
    public Response getBookings(@QueryParam("userId") Long userId,
                                @QueryParam("status") BookingReadStatus status) {
        return Response.ok(queryHandler.getBookings(userId, status)).build();
    }

    @GET
    @Path("/{id}")
    public Response getBooking(@PathParam("id") Long id) {
        BookingView booking = queryHandler.getBookingById(id);
        if (booking == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(booking).build();
    }
}
