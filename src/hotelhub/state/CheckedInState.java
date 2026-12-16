package hotelhub.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.RoomStatus;

public class CheckedInState extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public void checkOut(Booking booking) {
        booking.getRoom().setStatus(RoomStatus.DIRTY);
        booking.setState(new CheckedOutState());
    }

    @Override
    public void undoCheckIn(Booking booking) {
        booking.getRoom().setStatus(RoomStatus.AVAILABLE);
        booking.setState(new ConfirmedState());
    }
}