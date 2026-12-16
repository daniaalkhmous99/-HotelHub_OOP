package hotelhub.notification;

public interface BookingListener {
    void onEvent(BookingEvent event);
}