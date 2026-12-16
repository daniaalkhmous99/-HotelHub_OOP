package hotelhub.command;

import hotelhub.model.Money;
import hotelhub.service.BookingService;

public class CancelBookingCommand implements Command {

    private final BookingService bookingService;
    private final int bookingId;
    private Money refund;   // filled when the command is executed

    public CancelBookingCommand(BookingService bookingService, int bookingId) {
        this.bookingService = bookingService;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        refund = bookingService.cancel(bookingId);
    }

    @Override
    public void undo() {
        bookingService.undoCancel(bookingId);   // refused if a refund was already paid back
    }

    public Money getRefund() {
        return refund;
    }

    @Override
    public String getDescription() {
        return "Cancel booking #" + bookingId;
    }
}