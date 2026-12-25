package org.acme.booking.query;

import io.quarkus.mongodb.panache.PanacheMongoRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BookingReadRepository implements PanacheMongoRepositoryBase<BookingReadView, Long> {

    public BookingReadView findByLraId(String lraId) {
        return find("lraId", lraId).firstResult();
    }

    public long deleteByLraId(String lraId) {
        return delete("lraId", lraId);
    }
}
