package org.acme.booking.command;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BookingWriteRepository implements PanacheRepository<Booking> {

    public long deleteByLraId(String lraId) {
        return delete("lraId", lraId);
    }
}
