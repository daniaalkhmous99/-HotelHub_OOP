package hotelhub.service;

import java.util.List;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.HousekeepingTask;
import hotelhub.repository.HousekeepingTaskRepository;

public class HousekeepingService {

    private final HousekeepingTaskRepository taskRepository;

    public HousekeepingService(HousekeepingTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<HousekeepingTask> listTasks() {
        return taskRepository.findAll();
    }

    // the staff marks a room as cleaned: the task is completed and the room becomes AVAILABLE
    public void markCleaned(int roomNumber) {
        for (HousekeepingTask task : taskRepository.findAll()) {
            if (task.getRoom().getNumber() == roomNumber && !task.isCompleted()) {
                task.complete();
                return;
            }
        }
        throw new InvalidStateTransitionException("Room " + roomNumber + " has no pending cleaning task");
    }

    // used when a check-out is undone: the cleaning task is no longer needed
    public void removeTask(int bookingId) {
        taskRepository.removeByBookingId(bookingId);
    }
}