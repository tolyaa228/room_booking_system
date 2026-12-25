package org.acme.room.query;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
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

    public void onRoomCreated(@Observes(during = TransactionPhase.AFTER_SUCCESS) RoomCreatedEvent event) {
        readRepository.persistOrUpdate(new RoomReadView(
                event.roomId(),
                event.roomNumber(),
                event.pricePerNight(),
                event.status()
        ));
    }

    public void onRoomStatusChanged(@Observes(during = TransactionPhase.AFTER_SUCCESS) RoomStatusChangedEvent event) {
        RoomReadView view = readRepository.findById(event.roomId());
        if (view != null) {
            view.setStatus(event.status());
            readRepository.update(view);
        }
    }
}
