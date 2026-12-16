package hotelhub.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import hotelhub.exception.InvalidBookingException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.notification.BookingEventType;
import hotelhub.payment.PaymentGateway;
import hotelhub.refund.RefundCalculator;
import hotelhub.repository.BookingRepository;

public class BookingService {

    private final BookingRepository bookingRepository;
    private final PriceService priceService;
    private final BookingEventPublisher publisher;
    private PaymentGateway gateway;
    private final RefundCalculator refundCalculator;
    private final Clock clock;

    public BookingService(BookingRepository bookingRepository, PriceService priceService,
                          BookingEventPublisher publisher, PaymentGateway gateway,
                          RefundCalculator refundCalculator, Clock clock) {
        this.bookingRepository = bookingRepository;
        this.priceService = priceService;
        this.publisher = publisher;
        this.gateway = gateway;
        this.refundCalculator = refundCalculator;
        this.clock = clock;
    }

    // the manager can switch the payment provider at runtime
    public void setGateway(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public Booking findBooking(int bookingId) {
        Booking booking = bookingRepository.findById(bookingId);
        if (booking == null) {
            throw new InvalidBookingException("Booking #" + bookingId + " not found");
        }
        return booking;
    }

    public Booking createBooking(Booking booking) {
        Room room = booking.getRoom();

        // rooms under maintenance cannot be booked
        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException("Room " + room.getNumber() + " is under maintenance");
        }

        // no double-booking for overlapping dates
        for (Booking existing : bookingRepository.findAll()) {
            boolean sameRoom = existing.getRoom().getNumber() == room.getNumber();
            if (sameRoom && existing.blocksRoom() && existing.getDates().overlaps(booking.getDates())) {
                throw new RoomNotAvailableException("Room " + room.getNumber()
                        + " is not available for " + booking.getDates());
            }
        }

        // the price is calculated once and kept with the booking
        booking.setTotalPrice(priceService.calculateTotal(booking));
        bookingRepository.add(booking);
        publisher.publish(new BookingEvent(booking, BookingEventType.CREATED));
        return booking;
    }

    // if the payment is declined, PaymentFailedException is thrown and the booking stays PENDING
    public void pay(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.pay(gateway);
        booking.setPaymentGateway(gateway);   // the refund must go back through the same provider
        publisher.publish(new BookingEvent(booking, BookingEventType.CONFIRMED));
    }

    // cancels the booking and returns the refund amount
    public Money cancel(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.cancel();   // the state throws an exception if cancelling is not allowed

        Money refund = new Money("0").rounded();

        // a booking that was paid has a transaction id; an unpaid one has nothing to refund
        if (booking.getTransactionId() != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(clock), booking.getDates().getCheckIn());
            refund = refundCalculator.calculate(booking.getTotalPrice(), booking.getGuest(), days);

            // the providers reject a refund of 0, so we only call them for a real amount
            if (refund.getAmount().signum() > 0) {
                booking.getPaymentGateway().refund(booking.getTransactionId(), refund);
            }
        }

        booking.setRefundedAmount(refund);
        publisher.publish(new BookingEvent(booking, BookingEventType.CANCELLED));
        return refund;
    }

    public void checkIn(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.checkIn(LocalDate.now(clock));
        publisher.publish(new BookingEvent(booking, BookingEventType.CHECKED_IN));
    }

    public void checkOut(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.checkOut();
        publisher.publish(new BookingEvent(booking, BookingEventType.CHECKED_OUT));
    }

    public void markNoShow(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.markNoShow(LocalDate.now(clock));
        publisher.publish(new BookingEvent(booking, BookingEventType.NO_SHOW));
    }

    // ----- undo operations (used by the Command pattern) -----
    // the booking's state decides if the undo is allowed, otherwise it throws

    public void undoCreate(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.undoCreate();
        bookingRepository.remove(bookingId);
    }

    public void undoCheckIn(int bookingId) {
        findBooking(bookingId).undoCheckIn();
    }

    public void undoCheckOut(int bookingId) {
        findBooking(bookingId).undoCheckOut();
    }

    public void undoCancel(int bookingId) {
        findBooking(bookingId).undoCancel();
    }
}