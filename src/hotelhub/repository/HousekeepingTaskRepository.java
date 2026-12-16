package hotelhub.repository;

import java.util.List;

import hotelhub.model.HousekeepingTask;

public interface HousekeepingTaskRepository {

    void add(HousekeepingTask task);

    void removeByBookingId(int bookingId);

    List<HousekeepingTask> findAll();
}