package hotelhub.command;

import hotelhub.service.BookingService;

public class CheckInCommand implements Command {

    private final BookingService bookingService;
    private final int bookingId;

    public CheckInCommand(BookingService bookingService, int bookingId) {
        this.bookingService = bookingService;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkIn(bookingId);
    }

    @Override
    public void undo() {
        bookingService.undoCheckIn(bookingId);
    }

    @Override
    public String getDescription() {
        return "Check in booking #" + bookingId;
    }
}