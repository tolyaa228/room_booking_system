package org.acme.room.event;

import org.acme.room.Status;

public record RoomStatusChangedEvent(
        Long roomId,
        Status status
) {
}
