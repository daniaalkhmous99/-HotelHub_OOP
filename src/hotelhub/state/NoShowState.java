package hotelhub.state;

import hotelhub.model.BookingStatus;

public class NoShowState extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.NO_SHOW;
    }
}