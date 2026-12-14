package hotelhub.pricing;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;

public class StandardPricingPolicy implements PricingPolicy {

    // membership level -> discount factor (no if/switch on the level)
    private final Map<MembershipLevel, BigDecimal> membershipFactors = new HashMap<>();

    public StandardPricingPolicy() {
        membershipFactors.put(MembershipLevel.REGULAR, new BigDecimal("1.00"));
        membershipFactors.put(MembershipLevel.SILVER, new BigDecimal("0.95"));
        membershipFactors.put(MembershipLevel.GOLD, new BigDecimal("0.90"));
    }

    @Override
    public Money adjust(Money subtotal, Guest guest, DateRange dates) {
        Money result = subtotal;

        int month = dates.getCheckIn().getMonthValue();
        if (month == 7 || month == 8) {
            result = result.times(new BigDecimal("1.20"));      // summer season
        }

        if (dates.nights() >= 7) {
            result = result.times(new BigDecimal("0.90"));      // long stay
        }

        result = result.times(membershipFactors.get(guest.getLevel()));   // membership
        return result;
    }
}