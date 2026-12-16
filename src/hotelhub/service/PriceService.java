package hotelhub.service;

import java.math.BigDecimal;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.pricing.AirportPickupDecorator;
import hotelhub.pricing.BasePriceCalculator;
import hotelhub.pricing.ExtraBedDecorator;
import hotelhub.pricing.LateCheckoutDecorator;
import hotelhub.pricing.PriceCalculator;
import hotelhub.pricing.PricingPolicy;

public class PriceService {

    private static final BigDecimal VAT = new BigDecimal("1.16");

    private PricingPolicy policy;

    public PriceService(PricingPolicy policy) {
        this.policy = policy;
    }

    // the manager can switch the policy at runtime
    public void setPolicy(PricingPolicy policy) {
        this.policy = policy;
    }

    public Money calculateTotal(Booking booking) {
        // 1. subtotal: room charges + extras
        PriceCalculator calculator = new BasePriceCalculator();
        if (booking.hasExtraBed()) {
            calculator = new ExtraBedDecorator(calculator);
        }
        if (booking.hasAirportPickup()) {
            calculator = new AirportPickupDecorator(calculator);
        }
        if (booking.hasLateCheckout()) {
            calculator = new LateCheckoutDecorator(calculator);
        }
        Money subtotal = calculator.calculate(booking.getRoom(), booking.getDates().nights());

        // 2. adjustments of the active policy
        Money adjusted = policy.adjust(subtotal, booking.getGuest(), booking.getDates());

        // 3. VAT, then 4. rounding once at the end
        return adjusted.times(VAT).rounded();
    }
}