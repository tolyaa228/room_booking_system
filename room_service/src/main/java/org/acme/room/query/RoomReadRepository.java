package org.acme.room.query;

import io.quarkus.mongodb.panache.PanacheMongoRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RoomReadRepository implements PanacheMongoRepositoryBase<RoomReadView, Long> {
}
