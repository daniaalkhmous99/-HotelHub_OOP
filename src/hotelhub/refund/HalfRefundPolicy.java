package hotelhub.refund;

import java.math.BigDecimal;

import hotelhub.model.Guest;
import hotelhub.model.Money;

public class HalfRefundPolicy implements RefundPolicy {

    @Override
    public boolean appliesTo(Guest guest, long daysBeforeCheckIn) {
        return daysBeforeCheckIn >= 2 && daysBeforeCheckIn <= 6;
    }

    @Override
    public Money refund(Money total) {
        return total.times(new BigDecimal("0.50")).rounded();   // 50%
    }
}