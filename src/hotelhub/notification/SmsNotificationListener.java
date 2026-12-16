package hotelhub.notification;

import hotelhub.model.Booking;

public class SmsNotificationListener implements BookingListener {

    private final SmsSender smsSender;

    public SmsNotificationListener(SmsSender smsSender) {
        this.smsSender = smsSender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking booking = event.getBooking();

        if (!booking.getGuest().hasPhone()) {
            return;   // no phone number, so no SMS
        }

        String message = "Booking #" + booking.getId() + " is now " + event.getType();
        smsSender.send(booking.getGuest().getPhone(), message);
    }
}