package org.acme.booking.command;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.booking.client.RoomClient;
import org.acme.booking.client.RoomDTO;
import org.acme.booking.event.BookingCancelledEvent;
import org.acme.booking.event.BookingConfirmedEvent;
import org.acme.booking.event.BookingCreatedEvent;
import org.acme.booking.query.BookingReadStatus;
import org.acme.booking.query.BookingView;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.temporal.ChronoUnit;

@ApplicationScoped
public class BookingCommandHandler {

    private BookingWriteRepository writeRepository;
    private RoomClient roomClient;
    private Event<BookingCreatedEvent> bookingCreatedEvent;
    private Event<BookingConfirmedEvent> bookingConfirmedEvent;
    private Event<BookingCancelledEvent> bookingCancelledEvent;

    protected BookingCommandHandler() {
    }

    @Inject
    public BookingCommandHandler(BookingWriteRepository writeRepository,
                                 @RestClient RoomClient roomClient,
                                 Event<BookingCreatedEvent> bookingCreatedEvent,
                                 Event<BookingConfirmedEvent> bookingConfirmedEvent,
                                 Event<BookingCancelledEvent> bookingCancelledEvent) {
        this.writeRepository = writeRepository;
        this.roomClient = roomClient;
        this.bookingCreatedEvent = bookingCreatedEvent;
        this.bookingConfirmedEvent = bookingConfirmedEvent;
        this.bookingCancelledEvent = bookingCancelledEvent;
    }

    @Transactional
    public BookingView createBooking(CreateBookingCommand cmd, String lraId) {
        if (cmd == null || cmd.roomId() == null || cmd.checkIn() == null || cmd.checkOut() == null) {
            throw new WebApplicationException(
                    Response.status(Response.Status.BAD_REQUEST)
                            .type(MediaType.TEXT_PLAIN)
                            .entity("Необходимо указать roomId, checkIn и checkOut")
                            .build()
            );
        }

        RoomDTO room = roomClient.getRoomById(cmd.roomId());
        if ("UNAVAILABLE".equals(room.getStatus())) {
            throw new WebApplicationException(
                    Response.status(Response.Status.SERVICE_UNAVAILABLE)
                            .type(MediaType.TEXT_PLAIN)
                            .entity("Сервис комнат не доступен")
                            .build()
            );
        }

        try (Response response = roomClient.reserveRoom(cmd.roomId())) {
            if (response.getStatus() >= 400) {
                String msg = response.hasEntity()
                        ? response.readEntity(String.class)
                        : "Не удалось зарезервировать комнату";
                throw new WebApplicationException(
                        Response.status(response.getStatus())
                                .type(MediaType.TEXT_PLAIN)
                                .entity(msg)
                                .build()
                );
            }
        }

        if (cmd.userId() != null && cmd.userId().equals(999L)) {
            throw new WebApplicationException(
                    Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .type(MediaType.TEXT_PLAIN)
                            .entity("Ошибка")
                            .build()
            );
        }

        long days = ChronoUnit.DAYS.between(cmd.checkIn(), cmd.checkOut());
        Booking booking = new Booking();
        booking.setUserId(cmd.userId());
        booking.setRoomId(cmd.roomId());
        booking.setCheckIn(cmd.checkIn());
        booking.setCheckOut(cmd.checkOut());
        booking.setTotalPrice(days * room.getPricePerNight());
        booking.setLraId(lraId);
        writeRepository.persist(booking);

        bookingCreatedEvent.fire(new BookingCreatedEvent(
                booking.getId(),
                booking.getUserId(),
                booking.getRoomId(),
                room.getRoomNumber(),
                room.getPricePerNight(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getTotalPrice(),
                lraId
        ));

        return new BookingView(
                booking.getId(),
                booking.getUserId(),
                booking.getRoomId(),
                room.getRoomNumber(),
                room.getPricePerNight(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getTotalPrice(),
                BookingReadStatus.PENDING
        );
    }

    @Transactional
    public void compensateBooking(String lraId) {
        System.out.println("Компенсация бронирования. lraId: " + lraId);
        if (lraId == null) {
            return;
        }
        writeRepository.deleteByLraId(lraId);
        bookingCancelledEvent.fire(new BookingCancelledEvent(lraId));
    }

    @Transactional
    public void completeBooking(String lraId) {
        System.out.println("Бронирование завершено. lraId: " + lraId);
        if (lraId == null) {
            return;
        }
        bookingConfirmedEvent.fire(new BookingConfirmedEvent(lraId));
    }
}
