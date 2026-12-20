package org.acme.room.command;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RoomWriteRepository implements PanacheRepository<Room> {

    public Room findByLraId(String lraId) {
        return find("lraId", lraId).firstResult();
    }
}
