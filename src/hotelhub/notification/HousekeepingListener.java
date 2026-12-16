package hotelhub.notification;

import hotelhub.model.Booking;
import hotelhub.model.HousekeepingTask;
import hotelhub.repository.HousekeepingTaskRepository;

public class HousekeepingListener implements BookingListener {

    private final HousekeepingTaskRepository taskRepository;

    public HousekeepingListener(HousekeepingTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void onEvent(BookingEvent event) {
        if (event.getType() != BookingEventType.CHECKED_OUT) {
            return;   // housekeeping only cares about check-outs
        }
        Booking booking = event.getBooking();
        taskRepository.add(new HousekeepingTask(booking.getId(), booking.getRoom()));
    }
}