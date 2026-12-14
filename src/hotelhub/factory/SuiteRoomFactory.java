package hotelhub.factory;

import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.model.SuiteRoom;

public class SuiteRoomFactory implements RoomFactory {

    @Override
    public Room createRoom(int number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}