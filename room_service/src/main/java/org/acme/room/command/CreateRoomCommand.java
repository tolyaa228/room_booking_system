package org.acme.room.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreateRoomCommand(
        String roomNumber,
        Double pricePerNight
) {
}
