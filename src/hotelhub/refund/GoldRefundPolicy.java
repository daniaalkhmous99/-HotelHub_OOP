package hotelhub.refund;

import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;

public class GoldRefundPolicy implements RefundPolicy {

    @Override
    public boolean appliesTo(Guest guest, long daysBeforeCheckIn) {
        return guest.getLevel() == MembershipLevel.GOLD;
    }

    @Override
    public Money refund(Money total) {
        return total.rounded();   // 100%
    }
}