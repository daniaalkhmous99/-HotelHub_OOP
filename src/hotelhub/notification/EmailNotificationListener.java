package hotelhub.notification;

import hotelhub.model.Booking;

public class EmailNotificationListener implements BookingListener {

    private final EmailSender emailSender;

    public EmailNotificationListener(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking booking = event.getBooking();

        String subject = "Booking #" + booking.getId() + " - " + event.getType();
        String body = "Dear " + booking.getGuest().getName()
                + ", your booking for room " + booking.getRoom().getNumber()
                + " (" + booking.getDates() + ") is now " + event.getType() + ".";

        emailSender.send(booking.getGuest().getEmail(), subject, body);
    }
}