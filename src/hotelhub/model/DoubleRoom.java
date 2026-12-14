package hotelhub.model;

public class DoubleRoom extends Room {

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getTypeName() {
        return "DOUBLE";
    }

    @Override
    public Money calculateCharge(int nights) {
        Money room = new Money("80").times(nights);
        Money breakfast = new Money("10").times(nights);
        return room.plus(breakfast);
    }
}