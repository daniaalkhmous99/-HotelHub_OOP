package hotelhub.model;

import java.time.LocalDate;

import hotelhub.exception.InvalidBookingException;

public class BookingBuilder {

    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private boolean extraBed;
    private boolean airportPickup;
    private boolean lateCheckout;
    private String specialRequests;

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder dates(LocalDate checkIn, LocalDate checkOut) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        return this;
    }

    public BookingBuilder withExtraBed() {
        this.extraBed = true;
        return this;
    }

    public BookingBuilder withAirportPickup() {
        this.airportPickup = true;
        return this;
    }

    public BookingBuilder withLateCheckout() {
        this.lateCheckout = true;
        return this;
    }

    public BookingBuilder specialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
        return this;
    }

    public Booking build() {
        if (guest == null) {
            throw new InvalidBookingException("Guest is required");
        }
        if (room == null) {
            throw new InvalidBookingException("Room is required");
        }
        // DateRange checks that both dates exist and that check-out is after check-in
        DateRange dates = new DateRange(checkIn, checkOut);

        return new Booking(guest, room, dates, extraBed, airportPickup, lateCheckout, specialRequests);
    }
}