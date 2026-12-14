package hotelhub.refund;

import hotelhub.model.Guest;
import hotelhub.model.Money;

public class NoRefundPolicy implements RefundPolicy {

    @Override
    public boolean appliesTo(Guest guest, long daysBeforeCheckIn) {
        return daysBeforeCheckIn < 2;
    }

    @Override
    public Money refund(Money total) {
        return new Money("0").rounded();   // 0%
    }
}