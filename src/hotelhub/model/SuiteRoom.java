package hotelhub.model;

public class SuiteRoom extends Room {

    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getTypeName() {
        return "SUITE";
    }

    @Override
    public Money calculateCharge(int nights) {
        Money room = new Money("150").times(nights);
        Money butler = new Money("30").times(nights);
        Money basket = new Money("25");       // once per booking
        return room.plus(butler).plus(basket);
    }
}