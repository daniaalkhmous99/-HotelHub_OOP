package hotelhub.factory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import hotelhub.exception.InvalidRoomDataException;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;

public class RoomLoader {

    // room type name (like "SINGLE") -> the factory that creates it
    private final Map<String, RoomFactory> factories;

    public RoomLoader(Map<String, RoomFactory> factories) {
        this.factories = factories;
    }

    public List<Room> load(String fileName) throws IOException {
        List<Room> rooms = new ArrayList<>();
        List<String> lines = Files.readAllLines(Paths.get(fileName));

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;   // skip empty lines and comments
            }

            String[] parts = line.split(";");
            if (parts.length < 2) {
                throw new InvalidRoomDataException("Invalid line: " + line);
            }

            String type = parts[0].trim();
            int number = Integer.parseInt(parts[1].trim());
            RoomStatus status = RoomStatus.AVAILABLE;
            if (parts.length >= 3) {
                status = RoomStatus.valueOf(parts[2].trim());
            }

            RoomFactory factory = factories.get(type);
            if (factory == null) {
                throw new InvalidRoomDataException("Unknown room type: " + type);
            }
            rooms.add(factory.createRoom(number, status));
        }
        return rooms;
    }
}
