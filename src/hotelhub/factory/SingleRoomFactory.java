package hotelhub.factory;

import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.model.SingleRoom;

public class SingleRoomFactory implements RoomFactory {

    @Override
    public Room createRoom(int number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}