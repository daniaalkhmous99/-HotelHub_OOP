package hotelhub.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import hotelhub.model.HousekeepingTask;

public class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {

    private final List<HousekeepingTask> tasks = new ArrayList<>();

    @Override
    public void add(HousekeepingTask task) {
        tasks.add(task);
    }

    @Override
    public void removeByBookingId(int bookingId) {
        tasks.removeIf(task -> task.getBookingId() == bookingId);
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return Collections.unmodifiableList(tasks);
    }
}