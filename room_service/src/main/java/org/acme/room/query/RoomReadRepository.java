package org.acme.room.query;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RoomReadRepository implements PanacheRepository<RoomReadView> {
}
