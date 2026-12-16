package hotelhub.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import hotelhub.model.Booking;

public class InMemoryBookingRepository implements BookingRepository {

    private final List<Booking> bookings = new ArrayList<>();
    private int nextId = 1;

    @Override
    public void add(Booking booking) {
        booking.setId(nextId);
        nextId++;
        bookings.add(booking);
    }

    @Override
    public void remove(int bookingId) {
        bookings.removeIf(booking -> booking.getId() == bookingId);
    }

    @Override
    public Booking findById(int bookingId) {
        for (Booking booking : bookings) {
            if (booking.getId() == bookingId) {
                return booking;
            }
        }
        return null;
    }

    @Override
    public List<Booking> findAll() {
        return Collections.unmodifiableList(bookings);
    }
}