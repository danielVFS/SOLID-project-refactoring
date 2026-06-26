package com.daniel.solidproject.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.daniel.solidproject.order.entity.PaymentMethod;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@DisplayName("Payment processor factory tests")
class PaymentProcessorFactoryTest {

    @Test
    void getProcessor_shouldReturnExpectedProcessor_whenPaymentMethodIsSupported() {
        PaymentProcessor pixProcessor = new PixPaymentProcessor();
        PaymentProcessor boletoProcessor = new BoletoPaymentProcessor();
        PaymentProcessorFactory factory = new PaymentProcessorFactory(List.of(pixProcessor, boletoProcessor));

        PaymentProcessor processor = factory.getProcessor(PaymentMethod.PIX);

        assertSame(pixProcessor, processor);
    }

    @Test
    void getProcessor_shouldThrowBadRequest_whenPaymentMethodIsNotSupported() {
        PaymentProcessorFactory factory = new PaymentProcessorFactory(List.of(new PixPaymentProcessor()));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> factory.getProcessor(PaymentMethod.BOLETO)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
