package org.acme.room.query;

import org.acme.room.Status;
import org.acme.room.command.Room;

public record RoomView(
        Long id,
        String roomNumber,
        Double pricePerNight,
        Status status
) {
    public static RoomView from(RoomReadView view) {
        return new RoomView(view.getId(), view.getRoomNumber(), view.getPricePerNight(), view.getStatus());
    }

    public static RoomView from(Room room) {
        return new RoomView(room.getId(), room.getRoomNumber(), room.getPricePerNight(), room.getStatus());
    }
}
