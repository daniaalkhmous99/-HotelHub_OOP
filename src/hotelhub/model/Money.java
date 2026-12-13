package hotelhub.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

    private final BigDecimal amount;

    public Money(String value) {
        this.amount = new BigDecimal(value);
    }

    private Money(BigDecimal amount) {
        this.amount = amount;
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public Money times(int number) {
        return new Money(amount.multiply(BigDecimal.valueOf(number)));
    }

    public Money times(BigDecimal factor) {
        return new Money(amount.multiply(factor));
    }

    // rounding is done only once, on the final result
    public Money rounded() {
        return new Money(amount.setScale(2, RoundingMode.HALF_UP));
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}