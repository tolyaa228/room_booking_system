package org.acme.room.event;

import org.acme.room.Status;

public record RoomCreatedEvent(
        Long roomId,
        String roomNumber,
        Double pricePerNight,
        Status status
) {
}
