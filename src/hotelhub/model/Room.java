package hotelhub.model;

public abstract class Room {

    private final int number;
    private RoomStatus status;

    public Room(int number, RoomStatus status) {
        this.number = number;
        this.status = status;
    }

    public int getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public abstract String getTypeName();

    // each room type calculates its own charge for the given number of nights
    public abstract Money calculateCharge(int nights);
}