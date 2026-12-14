package hotelhub.refund;

import hotelhub.model.Guest;
import hotelhub.model.Money;

public interface RefundPolicy {

    // does this policy apply for this guest and this number of days before check-in?
    boolean appliesTo(Guest guest, long daysBeforeCheckIn);

    // the refund amount, rounded to 2 decimals
    Money refund(Money total);
}