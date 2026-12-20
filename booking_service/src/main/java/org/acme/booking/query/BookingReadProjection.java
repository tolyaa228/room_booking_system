package org.acme.booking.query;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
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

    @Transactional
    public void onBookingCreated(@Observes BookingCreatedEvent event) {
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
        readRepository.persist(view);
    }

    @Transactional
    public void onBookingConfirmed(@Observes BookingConfirmedEvent event) {
        if (event.lraId() == null) {
            return;
        }
        BookingReadView view = readRepository.findByLraId(event.lraId());
        if (view != null) {
            view.setStatus(BookingReadStatus.CONFIRMED);
        }
    }

    @Transactional
    public void onBookingCancelled(@Observes BookingCancelledEvent event) {
        if (event.lraId() == null) {
            return;
        }
        readRepository.deleteByLraId(event.lraId());
    }
}
