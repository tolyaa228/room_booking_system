package org.acme.booking.query;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class BookingQueryHandler {

    private BookingReadRepository readRepository;

    protected BookingQueryHandler() {
    }

    @Inject
    public BookingQueryHandler(BookingReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    public List<BookingView> getBookings(Long userId, BookingReadStatus status) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        if (userId != null) {
            query.append("userId = :userId");
            params.put("userId", userId);
        }
        if (status != null) {
            if (!query.isEmpty()) {
                query.append(" and ");
            }
            query.append("status = :status");
            params.put("status", status);
        }

        List<BookingReadView> views = params.isEmpty()
                ? readRepository.listAll()
                : readRepository.list(query.toString(), params);

        return views.stream()
                .map(BookingView::from)
                .toList();
    }

    public BookingView getBookingById(Long id) {
        BookingReadView view = readRepository.findById(id);
        return view != null ? BookingView.from(view) : null;
    }
}
