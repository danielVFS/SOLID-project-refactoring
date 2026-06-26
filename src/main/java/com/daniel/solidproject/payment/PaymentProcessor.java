package com.daniel.solidproject.payment;

import com.daniel.solidproject.order.entity.PaymentMethod;

public interface PaymentProcessor {

    PaymentMethod supportedPaymentMethod();

    PaymentResult process();
}
