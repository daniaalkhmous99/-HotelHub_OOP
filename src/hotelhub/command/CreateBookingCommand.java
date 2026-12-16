package hotelhub.command;

import hotelhub.model.Booking;
import hotelhub.service.BookingService;

public class CreateBookingCommand implements Command {

    private final BookingService bookingService;
    private final Booking booking;

    public CreateBookingCommand(BookingService bookingService, Booking booking) {
        this.bookingService = bookingService;
        this.booking = booking;
    }

    @Override
    public void execute() {
        bookingService.createBooking(booking);
    }

    @Override
    public void undo() {
        bookingService.undoCreate(booking.getId());
    }

    @Override
    public String getDescription() {
        return "Create booking #" + booking.getId() + " (guest: " + booking.getGuest().getName()
                + ", room: " + booking.getRoom().getNumber() + ")";
    }
}