package org.acme.booking.query;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BookingReadRepository implements PanacheRepository<BookingReadView> {

    public BookingReadView findByLraId(String lraId) {
        return find("lraId", lraId).firstResult();
    }

    public long deleteByLraId(String lraId) {
        return delete("lraId", lraId);
    }
}
