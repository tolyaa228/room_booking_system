package org.acme.booking.query;

import java.time.LocalDate;

public record BookingView(
        Long id,
        Long userId,
        Long roomId,
        String roomNumber,
        Double pricePerNight,
        LocalDate checkIn,
        LocalDate checkOut,
        Double totalPrice,
        BookingReadStatus status
) {
    public static BookingView from(BookingReadView view) {
        return new BookingView(
                view.getBookingId(),
                view.getUserId(),
                view.getRoomId(),
                view.getRoomNumber(),
                view.getPricePerNight(),
                view.getCheckIn(),
                view.getCheckOut(),
                view.getTotalPrice(),
                view.getStatus()
        );
    }
}
