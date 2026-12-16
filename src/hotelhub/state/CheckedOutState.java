package hotelhub.state;

import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.RoomStatus;

public class CheckedOutState extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_OUT;
    }

    @Override
    public void undoCheckOut(Booking booking) {
        // only possible while the room is still dirty (not cleaned yet)
        if (booking.getRoom().getStatus() != RoomStatus.DIRTY) {
            throw new UndoNotAllowedException("Cannot undo the check-out: room "
                    + booking.getRoom().getNumber() + " was already cleaned");
        }
        booking.getRoom().setStatus(RoomStatus.OCCUPIED);
        booking.setState(new CheckedInState());
    }
}