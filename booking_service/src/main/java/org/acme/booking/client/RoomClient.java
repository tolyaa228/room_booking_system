package org.acme.booking.client;

import io.quarkus.rest.client.reactive.ClientExceptionMapper;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "room-api")
@Path("rooms")
public interface RoomClient {

    @ClientExceptionMapper
    static RuntimeException toException(Response response) {
        if (response.getStatus() >= 400 && response.getStatus() < 500) {
            String body = response.hasEntity()
                    ? response.readEntity(String.class)
                    : response.getStatusInfo().getReasonPhrase();
            return new RoomClientException(body, response.getStatus());
        }
        return null;
    }

    @GET
    @Path("/{id}")
    @CircuitBreaker(
            requestVolumeThreshold = 4,
            failureRatio = 0.5,
            delay = 5000,
            successThreshold = 2,
            skipOn = RoomClientException.class
    )
    @Fallback(
            fallbackMethod = "getRoomFallback",
            skipOn = RoomClientException.class
    )
    RoomDTO getRoomById(@PathParam("id") Long id);

    @PUT
    @Path("/{id}/reserve")
    @CircuitBreaker(
            requestVolumeThreshold = 4,
            failureRatio = 0.5,
            delay = 5000,
            successThreshold = 2,
            skipOn = RoomClientException.class
    )
    @Fallback(
            fallbackMethod = "reserveRoomFallback",
            skipOn = RoomClientException.class
    )
    Response reserveRoom(@PathParam("id") Long id);

    default RoomDTO getRoomFallback(Long id) {
        System.out.println("Сервис комнат не доступен");
        RoomDTO fallback = new RoomDTO();
        fallback.setId(id);
        fallback.setStatus("UNAVAILABLE");
        fallback.setPricePerNight(0.0);
        return fallback;
    }

    default Response reserveRoomFallback(Long id) {
        System.out.println("Сервис комнат не доступен");
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .type(MediaType.TEXT_PLAIN)
                .entity("Сервис комнат не доступен")
                .build();
    }
}
