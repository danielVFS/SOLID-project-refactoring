package com.daniel.solidproject.payment;

import com.daniel.solidproject.order.entity.OrderStatus;
import com.daniel.solidproject.order.entity.PaymentMethod;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class BoletoPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentMethod supportedPaymentMethod() {
        return PaymentMethod.BOLETO;
    }

    @Override
    public PaymentResult process() {
        return new PaymentResult(OrderStatus.WAITING_PAYMENT, "BOLETO-" + UUID.randomUUID());
    }
}
