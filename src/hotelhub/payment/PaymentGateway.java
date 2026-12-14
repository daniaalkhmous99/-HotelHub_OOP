package hotelhub.payment;

import hotelhub.model.Money;

public interface PaymentGateway {

    // returns a transaction id, or throws PaymentFailedException if declined
    String charge(Money amount, String reference);

    void refund(String transactionId, Money amount);
}