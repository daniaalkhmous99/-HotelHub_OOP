package hotelhub.ui;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;

import hotelhub.exception.PaymentFailedException;
import hotelhub.model.Money;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.PaymentGateway;

public class TestPayment {
    public static void main(String[] args) {
        PaymentGateway payFast = new PayFastAdapter(new PayFastClient(), "key");
        PaymentGateway globalPay = new GlobalPayAdapter(new GlobalPayGateway(), "token");

        // Y2: over the GlobalPay limit
        try {
            globalPay.charge(new Money("3784.50"), "Y2");
        } catch (PaymentFailedException e) {
            System.out.println(e.getMessage());
        }

        // Y3: same amount with PayFast
        System.out.println(payFast.charge(new Money("3784.50"), "Y2"));
    }
}