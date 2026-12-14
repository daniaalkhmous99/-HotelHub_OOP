package hotelhub.payment;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;

import hotelhub.exception.PaymentFailedException;
import hotelhub.model.Money;

public class GlobalPayAdapter implements PaymentGateway {

    private static final String CURRENCY = "USD";

    private final GlobalPayGateway gateway;
    private final String apiToken;

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken) {
        this.gateway = gateway;
        this.apiToken = apiToken;
    }

    @Override
    public String charge(Money amount, String reference) {
        try {
            return gateway.charge(apiToken, amount.rounded().getAmount(), CURRENCY, reference);
        } catch (GlobalPayException e) {
            throw new PaymentFailedException("Payment declined by GlobalPay: " + e.getMessage());
        }
    }

    @Override
    public void refund(String transactionId, Money amount) {
        try {
            gateway.refund(apiToken, transactionId, amount.rounded().getAmount());
        } catch (GlobalPayException e) {
            throw new PaymentFailedException("GlobalPay refund failed: " + e.getMessage());
        }
    }
}