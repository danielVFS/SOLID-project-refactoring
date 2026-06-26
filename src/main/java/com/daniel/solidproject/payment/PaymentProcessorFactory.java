package com.daniel.solidproject.payment;

import com.daniel.solidproject.order.entity.PaymentMethod;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PaymentProcessorFactory {

    private final Map<PaymentMethod, PaymentProcessor> processors;

    public PaymentProcessorFactory(List<PaymentProcessor> processors) {
        this.processors = new EnumMap<>(PaymentMethod.class);
        processors.forEach(processor -> this.processors.put(processor.supportedPaymentMethod(), processor));
    }

    public PaymentProcessor getProcessor(PaymentMethod paymentMethod) {
        PaymentProcessor processor = processors.get(paymentMethod);
        if (processor == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported payment method");
        }

        return processor;
    }
}
