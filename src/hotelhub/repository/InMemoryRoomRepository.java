package hotelhub.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import hotelhub.model.Room;

public class InMemoryRoomRepository implements RoomRepository {

    private final List<Room> rooms = new ArrayList<>();

    @Override
    public void add(Room room) {
        rooms.add(room);
    }

    @Override
    public Room findByNumber(int number) {
        for (Room room : rooms) {
            if (room.getNumber() == number) {
                return room;
            }
        }
        return null;
    }

    @Override
    public List<Room> findByType(String typeName) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (room.getTypeName().equals(typeName)) {
                result.add(room);
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<Room> findAll() {
        return Collections.unmodifiableList(rooms);
    }
}