package hotelhub.state;

import java.time.LocalDate;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.Booking;
import hotelhub.payment.PaymentGateway;

public abstract class AbstractBookingState implements BookingState {

    @Override
    public void pay(Booking booking, PaymentGateway gateway) {
        throw notAllowed("pay");
    }

    @Override
    public void checkIn(Booking booking, LocalDate today) {
        throw notAllowed("check in");
    }

    @Override
    public void checkOut(Booking booking) {
        throw notAllowed("check out");
    }

    @Override
    public void cancel(Booking booking) {
        throw notAllowed("cancel");
    }

    @Override
    public void markNoShow(Booking booking, LocalDate today) {
        throw notAllowed("mark as no-show");
    }

    @Override
    public boolean blocksRoom() {
        return true;
    }

    private InvalidStateTransitionException notAllowed(String action) {
        return new InvalidStateTransitionException(
                "Cannot " + action + " a booking that is " + getStatus());
    }
}