package hotelhub.state;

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
}