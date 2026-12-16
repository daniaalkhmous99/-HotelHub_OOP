package hotelhub.state;

import java.time.LocalDate;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.RoomStatus;

public class ConfirmedState extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public void checkIn(Booking booking, LocalDate today) {
        if (!today.equals(booking.getDates().getCheckIn())) {
            throw new InvalidStateTransitionException(
                    "Check-in is only possible on the check-in date: " + booking.getDates().getCheckIn());
        }
        if (booking.getRoom().getStatus() == RoomStatus.DIRTY) {
            throw new InvalidStateTransitionException(
                    "Room " + booking.getRoom().getNumber() + " is dirty and must be cleaned first");
        }
        booking.getRoom().setStatus(RoomStatus.OCCUPIED);
        booking.setState(new CheckedInState());
    }

    @Override
    public void cancel(Booking booking) {
        booking.setState(new CancelledState());   // the refund is handled by the service
    }

    @Override
    public void markNoShow(Booking booking, LocalDate today) {
        if (today.isBefore(booking.getDates().getCheckIn())) {
            throw new InvalidStateTransitionException(
                    "A booking can be marked as no-show only on or after its check-in date");
        }
        booking.setState(new NoShowState());      // no refund
    }
}