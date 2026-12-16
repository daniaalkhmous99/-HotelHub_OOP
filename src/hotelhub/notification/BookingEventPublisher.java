package hotelhub.notification;

import java.util.ArrayList;
import java.util.List;

public class BookingEventPublisher {

    private final List<BookingListener> listeners = new ArrayList<>();

    public void subscribe(BookingListener listener) {
        listeners.add(listener);
    }

    public void publish(BookingEvent event) {
        for (BookingListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}