package hotelhub.pricing;

import hotelhub.model.Money;
import hotelhub.model.Room;

public interface PriceCalculator {
    Money calculate(Room room, int nights);
}