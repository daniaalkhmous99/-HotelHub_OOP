package hotelhub.notification;

import hotelhub.model.Booking;

public class BookingEvent {

    private final Booking booking;
    private final BookingEventType type;

    public BookingEvent(Booking booking, BookingEventType type) {
        this.booking = booking;
        this.type = type;
    }

    public Booking getBooking() {
        return booking;
    }

    public BookingEventType getType() {
        return type;
    }
}
