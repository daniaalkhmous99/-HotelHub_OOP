package hotelhub.service;

import hotelhub.exception.InvalidBookingException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.model.Booking;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.notification.BookingEventType;
import hotelhub.payment.PaymentGateway;
import hotelhub.repository.BookingRepository;

public class BookingService {

    private final BookingRepository bookingRepository;
    private final PriceService priceService;
    private final BookingEventPublisher publisher;
    private PaymentGateway gateway;

    public BookingService(BookingRepository bookingRepository, PriceService priceService,
                          BookingEventPublisher publisher, PaymentGateway gateway) {
        this.bookingRepository = bookingRepository;
        this.priceService = priceService;
        this.publisher = publisher;
        this.gateway = gateway;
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
        publisher.publish(new BookingEvent(booking, BookingEventType.CONFIRMED));
    }
}