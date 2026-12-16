package hotelhub.repository;

import java.util.List;

import hotelhub.model.Booking;

public interface BookingRepository {

    // gives the booking an id and stores it
    void add(Booking booking);

    void remove(int bookingId);

    Booking findById(int bookingId);

    List<Booking> findAll();
}