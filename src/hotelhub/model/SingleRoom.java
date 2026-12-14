package hotelhub.model;

public class SingleRoom extends Room {

    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getTypeName() {
        return "SINGLE";
    }

    @Override
    public Money calculateCharge(int nights) {
        return new Money("50").times(nights);
    }
}
