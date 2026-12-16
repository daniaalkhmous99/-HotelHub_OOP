package hotelhub.state;

import java.time.LocalDate;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.exception.UndoNotAllowedException;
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

    // ----- undo: refused by default, each state allows only what fits it -----

    @Override
    public void undoCreate(Booking booking) {
        throw cannotUndo("the creation of");
    }

    @Override
    public void undoCheckIn(Booking booking) {
        throw cannotUndo("the check-in of");
    }

    @Override
    public void undoCheckOut(Booking booking) {
        throw cannotUndo("the check-out of");
    }

    @Override
    public void undoCancel(Booking booking) {
        throw cannotUndo("the cancellation of");
    }

    private InvalidStateTransitionException notAllowed(String action) {
        return new InvalidStateTransitionException(
                "Cannot " + action + " a booking that is " + getStatus());
    }

    private UndoNotAllowedException cannotUndo(String action) {
        return new UndoNotAllowedException(
                "Cannot undo " + action + " a booking that is " + getStatus());
    }
}