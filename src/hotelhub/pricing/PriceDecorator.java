package hotelhub.pricing;

import hotelhub.model.Money;
import hotelhub.model.Room;

public abstract class PriceDecorator implements PriceCalculator {

    private final PriceCalculator wrapped;

    public PriceDecorator(PriceCalculator wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public Money calculate(Room room, int nights) {
        return wrapped.calculate(room, nights).plus(extraCharge(nights));
    }

    // each extra decides its own charge
    protected abstract Money extraCharge(int nights);
}