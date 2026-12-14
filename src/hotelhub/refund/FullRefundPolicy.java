package hotelhub.refund;

import hotelhub.model.Guest;
import hotelhub.model.Money;

public class FullRefundPolicy implements RefundPolicy {

    @Override
    public boolean appliesTo(Guest guest, long daysBeforeCheckIn) {
        return daysBeforeCheckIn >= 7;
    }

    @Override
    public Money refund(Money total) {
        return total.rounded();   // 100%
    }
}