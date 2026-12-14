package hotelhub.pricing;

import hotelhub.model.Money;

public class AirportPickupDecorator extends PriceDecorator {

    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(int nights) {
        return new Money("20");   // once per booking
    }
}