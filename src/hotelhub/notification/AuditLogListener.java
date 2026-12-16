package hotelhub.notification;

import hotelhub.model.Booking;
import hotelhub.repository.AuditLog;

public class AuditLogListener implements BookingListener {

    private final AuditLog auditLog;

    public AuditLogListener(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking booking = event.getBooking();
        auditLog.record("Booking #" + booking.getId() + " " + event.getType()
                + " (guest: " + booking.getGuest().getName()
                + ", room: " + booking.getRoom().getNumber() + ")");
    }
}