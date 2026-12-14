package hotelhub.factory;

import hotelhub.model.DoubleRoom;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;

public class DoubleRoomFactory implements RoomFactory {

    @Override
    public Room createRoom(int number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}