package org.acme.booking.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreateBookingCommand(
        Long userId,
        Long roomId,
        LocalDate checkIn,
        LocalDate checkOut
) {
}
