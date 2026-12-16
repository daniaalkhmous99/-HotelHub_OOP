package hotelhub.command;

import hotelhub.service.BookingService;
import hotelhub.service.HousekeepingService;

public class CheckOutCommand implements Command {

    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final int bookingId;

    public CheckOutCommand(BookingService bookingService, HousekeepingService housekeepingService,
                           int bookingId) {
        this.bookingService = bookingService;
        this.housekeepingService = housekeepingService;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkOut(bookingId);
    }

    @Override
    public void undo() {
        bookingService.undoCheckOut(bookingId);    // refused if the room was already cleaned
        housekeepingService.removeTask(bookingId); // only reached if the undo succeeded
    }

    @Override
    public String getDescription() {
        return "Check out booking #" + bookingId;
    }
}