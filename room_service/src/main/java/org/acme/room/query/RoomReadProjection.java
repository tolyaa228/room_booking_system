package org.acme.room.query;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.room.event.RoomCreatedEvent;
import org.acme.room.event.RoomStatusChangedEvent;

@ApplicationScoped
public class RoomReadProjection {

    private RoomReadRepository readRepository;

    protected RoomReadProjection() {
    }

    @Inject
    public RoomReadProjection(RoomReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    @Transactional
    public void onRoomCreated(@Observes RoomCreatedEvent event) {
        readRepository.persist(new RoomReadView(
                event.roomId(),
                event.roomNumber(),
                event.pricePerNight(),
                event.status()
        ));
    }

    @Transactional
    public void onRoomStatusChanged(@Observes RoomStatusChangedEvent event) {
        RoomReadView view = readRepository.findById(event.roomId());
        if (view != null) {
            view.setStatus(event.status());
        }
    }
}
