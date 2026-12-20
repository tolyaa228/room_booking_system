package org.acme.room.query;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.room.Status;

import java.util.List;

@ApplicationScoped
public class RoomQueryHandler {

    private RoomReadRepository readRepository;

    protected RoomQueryHandler() {
    }

    @Inject
    public RoomQueryHandler(RoomReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    public List<RoomView> getRooms(Status status) {
        List<RoomReadView> views = status != null
                ? readRepository.list("status", status)
                : readRepository.listAll();
        return views.stream()
                .map(RoomView::from)
                .toList();
    }

    public RoomView getRoomById(Long id) {
        RoomReadView view = readRepository.findById(id);
        return view != null ? RoomView.from(view) : null;
    }
}
