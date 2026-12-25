package org.acme.booking.query;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import org.acme.booking.event.BookingCancelledEvent;
import org.acme.booking.event.BookingConfirmedEvent;
import org.acme.booking.event.BookingCreatedEvent;

@ApplicationScoped
public class BookingReadProjection {

    private BookingReadRepository readRepository;

    protected BookingReadProjection() {
    }

    @Inject
    public BookingReadProjection(BookingReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    public void onBookingCreated(@Observes(during = TransactionPhase.AFTER_SUCCESS) BookingCreatedEvent event) {
        BookingReadView view = new BookingReadView();
        view.setBookingId(event.bookingId());
        view.setUserId(event.userId());
        view.setRoomId(event.roomId());
        view.setRoomNumber(event.roomNumber());
        view.setPricePerNight(event.pricePerNight());
        view.setCheckIn(event.checkIn());
        view.setCheckOut(event.checkOut());
        view.setTotalPrice(event.totalPrice());
        view.setLraId(event.lraId());
        view.setStatus(BookingReadStatus.PENDING);
        readRepository.persistOrUpdate(view);
    }

    public void onBookingConfirmed(@Observes(during = TransactionPhase.AFTER_SUCCESS) BookingConfirmedEvent event) {
        if (event.lraId() == null) {
            return;
        }
        BookingReadView view = readRepository.findByLraId(event.lraId());
        if (view != null) {
            view.setStatus(BookingReadStatus.CONFIRMED);
            readRepository.update(view);
        }
    }

    public void onBookingCancelled(@Observes(during = TransactionPhase.AFTER_SUCCESS) BookingCancelledEvent event) {
        if (event.lraId() == null) {
            return;
        }
        readRepository.deleteByLraId(event.lraId());
    }
}
