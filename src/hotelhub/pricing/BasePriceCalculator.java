package hotelhub.pricing;

import hotelhub.model.Money;
import hotelhub.model.Room;

public class BasePriceCalculator implements PriceCalculator {

    @Override
    public Money calculate(Room room, int nights) {
        return room.calculateCharge(nights);
    }
}