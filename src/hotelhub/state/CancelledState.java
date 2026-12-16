package hotelhub.state;

import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;

public class CancelledState extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CANCELLED;
    }

    @Override
    public boolean blocksRoom() {
        return false;
    }

    @Override
    public void undoCancel(Booking booking) {
        // a refund that was already paid back cannot be taken back
        if (booking.getRefundedAmount().getAmount().signum() > 0) {
            throw new UndoNotAllowedException("Cannot undo the cancellation: the refund of "
                    + booking.getRefundedAmount() + " USD was already paid back to the guest");
        }
        // a paid booking goes back to CONFIRMED, an unpaid one back to PENDING
        if (booking.getTransactionId() != null) {
            booking.setState(new ConfirmedState());
        } else {
            booking.setState(new PendingState());
        }
    }
}