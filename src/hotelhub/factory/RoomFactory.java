package hotelhub.factory;

import hotelhub.model.Room;
import hotelhub.model.RoomStatus;

public interface RoomFactory {
    Room createRoom(int number, RoomStatus status);
}