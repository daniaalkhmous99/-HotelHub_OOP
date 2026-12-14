package hotelhub.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.thirdparty.PayFastClient;

import hotelhub.exception.PaymentFailedException;
import hotelhub.model.Money;

public class PayFastAdapter implements PaymentGateway {

    private static final String CURRENCY = "USD";

    private final PayFastClient client;
    private final String merchantKey;

    public PayFastAdapter(PayFastClient client, String merchantKey) {
        this.client = client;
        this.merchantKey = merchantKey;
    }

    @Override
    public String charge(Money amount, String reference) {
        int code = client.makeTxn(merchantKey, toCents(amount), CURRENCY);
        if (code != 0) {
            throw new PaymentFailedException(messageFor(code));
        }
        return "PF-" + reference;   // PayFast gives no transaction id, so we make one
    }

    @Override
    public void refund(String transactionId, Money amount) {
        int code = client.reverseTxn(merchantKey, toCents(amount));
        if (code != 0) {
            throw new PaymentFailedException("PayFast refund failed: " + messageFor(code));
        }
    }

    // PayFast works in cents: 174.00 -> 17400
    private long toCents(Money amount) {
        return amount.getAmount()
                .multiply(new BigDecimal("100"))
                .setScale(0, RoundingMode.HALF_UP)
                .longValue();
    }

    // the SDK error codes stay inside this class
    private String messageFor(int code) {
        if (code == 451) {
            return "Payment declined: amount is over the PayFast limit";
        }
        return "Payment declined: invalid amount";
    }
}