package org.acme.booking.event;

import java.time.LocalDate;

public record BookingCreatedEvent(
        Long bookingId,
        Long userId,
        Long roomId,
        String roomNumber,
        Double pricePerNight,
        LocalDate checkIn,
        LocalDate checkOut,
        Double totalPrice,
        String lraId
) {
}
