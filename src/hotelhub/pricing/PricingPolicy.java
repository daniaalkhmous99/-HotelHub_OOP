package hotelhub.pricing;

import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Money;

public interface PricingPolicy {

    // takes the subtotal (room charges + extras) and applies the adjustments.
    // VAT and rounding are NOT done here.
    Money adjust(Money subtotal, Guest guest, DateRange dates);
}