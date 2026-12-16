package hotelhub.repository;

import java.util.List;

import hotelhub.model.Room;

public interface RoomRepository {

    void add(Room room);

    Room findByNumber(int number);

    List<Room> findByType(String typeName);

    List<Room> findAll();
}