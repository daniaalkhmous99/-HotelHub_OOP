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
}