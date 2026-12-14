package hotelhub.pricing;

import hotelhub.model.Money;

public class ExtraBedDecorator extends PriceDecorator {

    public ExtraBedDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(int nights) {
        return new Money("15").times(nights);   // 15 per night
    }
}