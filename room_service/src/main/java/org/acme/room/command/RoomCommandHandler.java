package org.acme.room.command;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.room.Status;
import org.acme.room.event.RoomCreatedEvent;
import org.acme.room.event.RoomStatusChangedEvent;
import org.acme.room.query.RoomView;

@ApplicationScoped
public class RoomCommandHandler {

    private RoomWriteRepository writeRepository;
    private Event<RoomCreatedEvent> roomCreatedEvent;
    private Event<RoomStatusChangedEvent> roomStatusChangedEvent;

    protected RoomCommandHandler() {
    }

    @Inject
    public RoomCommandHandler(RoomWriteRepository writeRepository,
                              Event<RoomCreatedEvent> roomCreatedEvent,
                              Event<RoomStatusChangedEvent> roomStatusChangedEvent) {
        this.writeRepository = writeRepository;
        this.roomCreatedEvent = roomCreatedEvent;
        this.roomStatusChangedEvent = roomStatusChangedEvent;
    }

    @Transactional
    public RoomView createRoom(CreateRoomCommand cmd) {
        if (cmd == null || cmd.roomNumber() == null || cmd.pricePerNight() == null) {
            throw new WebApplicationException(
                    Response.status(Response.Status.BAD_REQUEST)
                            .type(MediaType.TEXT_PLAIN)
                            .entity("Необходимо указать roomNumber и pricePerNight")
                            .build()
            );
        }

        Room room = new Room();
        room.setRoomNumber(cmd.roomNumber());
        room.setPricePerNight(cmd.pricePerNight());
        room.setStatus(Status.AVAILABLE);
        writeRepository.persist(room);

        roomCreatedEvent.fire(new RoomCreatedEvent(
                room.getId(),
                room.getRoomNumber(),
                room.getPricePerNight(),
                room.getStatus()
        ));

        return RoomView.from(room);
    }

    @Transactional
    public Response reserveRoom(Long id, String lraId) {
        Room room = writeRepository.findById(id);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .type(MediaType.TEXT_PLAIN)
                    .entity("Комната не найдена")
                    .build();
        }
        if (Status.RESERVED.equals(room.getStatus())) {
            return Response.status(Response.Status.CONFLICT)
                    .type(MediaType.TEXT_PLAIN)
                    .entity("Комната забронирована")
                    .build();
        }

        System.out.println("Начато резервирование комнаты. lraId: " + lraId);
        room.setLraId(lraId);
        room.setStatus(Status.RESERVED);

        roomStatusChangedEvent.fire(new RoomStatusChangedEvent(room.getId(), Status.RESERVED));
        return Response.ok().build();
    }

    @Transactional
    public void cancelReservation(String lraId) {
        System.out.println("Отмена резервирования комнаты. lraId: " + lraId);
        if (lraId == null) {
            return;
        }
        Room room = writeRepository.findByLraId(lraId);
        if (room != null) {
            room.setStatus(Status.AVAILABLE);
            room.setLraId(null);
            roomStatusChangedEvent.fire(new RoomStatusChangedEvent(room.getId(), Status.AVAILABLE));
        }
    }

    @Transactional
    public void completeReservation(String lraId) {
        System.out.println("Закончено резервирование комнаты. lraId: " + lraId);
        if (lraId == null) {
            return;
        }
        Room room = writeRepository.findByLraId(lraId);
        if (room != null) {
            room.setLraId(null);
        }
    }
}
