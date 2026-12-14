package hotelhub.refund;

import java.util.List;

import hotelhub.model.Guest;
import hotelhub.model.Money;

public class RefundCalculator {

    private final List<RefundPolicy> policies;

    public RefundCalculator(List<RefundPolicy> policies) {
        this.policies = policies;
    }

    public Money calculate(Money total, Guest guest, long daysBeforeCheckIn) {
        for (RefundPolicy policy : policies) {
            if (policy.appliesTo(guest, daysBeforeCheckIn)) {
                return policy.refund(total);
            }
        }
        return new Money("0").rounded();
    }
}