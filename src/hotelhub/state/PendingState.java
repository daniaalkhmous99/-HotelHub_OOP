package hotelhub.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.payment.PaymentGateway;

public class PendingState extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.PENDING;
    }

    @Override
    public void pay(Booking booking, PaymentGateway gateway) {
        // if the payment is declined, an exception is thrown and the state stays PENDING
        String transactionId = gateway.charge(booking.getTotalPrice(), "BOOKING-" + booking.getId());
        booking.setTransactionId(transactionId);
        booking.setState(new ConfirmedState());
    }

    @Override
    public void cancel(Booking booking) {
        booking.setState(new CancelledState());   // nothing to refund
    }

    @Override
    public void undoCreate(Booking booking) {
        // allowed: an unpaid booking can be taken back (the command removes it from the repository)
    }
}