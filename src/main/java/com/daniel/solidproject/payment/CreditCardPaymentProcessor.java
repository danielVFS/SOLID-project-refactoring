package com.daniel.solidproject.payment;

import com.daniel.solidproject.order.entity.OrderStatus;
import com.daniel.solidproject.order.entity.PaymentMethod;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CreditCardPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentMethod supportedPaymentMethod() {
        return PaymentMethod.CREDIT_CARD;
    }

    @Override
    public PaymentResult process() {
        return new PaymentResult(OrderStatus.PAYMENT_APPROVED, "CARD-" + UUID.randomUUID());
    }
}
