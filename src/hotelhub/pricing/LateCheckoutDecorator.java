package hotelhub.pricing;

import hotelhub.model.Money;

public class LateCheckoutDecorator extends PriceDecorator {

    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(int nights) {
        return new Money("25");   // once per booking
    }
}