package hotelhub.pricing;

import java.math.BigDecimal;

import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Money;

public class RamadanOfferPolicy implements PricingPolicy {

    @Override
    public Money adjust(Money subtotal, Guest guest, DateRange dates) {
        return subtotal.times(new BigDecimal("0.85"));
    }
}