package hotelhub.state;

import java.time.LocalDate;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.payment.PaymentGateway;

public interface BookingState {

    BookingStatus getStatus();

    void pay(Booking booking, PaymentGateway gateway);

    void checkIn(Booking booking, LocalDate today);

    void checkOut(Booking booking);

    void cancel(Booking booking);

    void markNoShow(Booking booking, LocalDate today);

    // does a booking in this state keep its room reserved?
    boolean blocksRoom();

    // ----- undo operations (used by the Command pattern) -----

    void undoCreate(Booking booking);

    void undoCheckIn(Booking booking);

    void undoCheckOut(Booking booking);

    void undoCancel(Booking booking);
}