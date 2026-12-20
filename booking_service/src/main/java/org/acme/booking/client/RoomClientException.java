package org.acme.booking.client;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class RoomClientException extends WebApplicationException {

    public RoomClientException(String message, int status) {
        super(message, Response.status(status).type(MediaType.TEXT_PLAIN).entity(message).build());
    }
}
