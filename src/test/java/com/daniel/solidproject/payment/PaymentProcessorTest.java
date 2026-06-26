package com.daniel.solidproject.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.daniel.solidproject.order.entity.OrderStatus;
import com.daniel.solidproject.order.entity.PaymentMethod;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("Payment processor tests")
class PaymentProcessorTest {

    @ParameterizedTest
    @MethodSource("processors")
    void process_shouldReturnExpectedPaymentResult_whenProcessorIsUsed(
            PaymentProcessor processor,
            PaymentMethod expectedPaymentMethod,
            OrderStatus expectedStatus,
            String expectedAuthorizationCodePrefix
    ) {
        PaymentResult result = processor.process();

        assertEquals(expectedPaymentMethod, processor.supportedPaymentMethod());
        assertEquals(expectedStatus, result.status());
        assertTrue(result.authorizationCode().startsWith(expectedAuthorizationCodePrefix));
    }

    private static Stream<Arguments> processors() {
        return Stream.of(
                Arguments.of(
                        new CreditCardPaymentProcessor(),
                        PaymentMethod.CREDIT_CARD,
                        OrderStatus.PAYMENT_APPROVED,
                        "CARD-"
                ),
                Arguments.of(
                        new PixPaymentProcessor(),
                        PaymentMethod.PIX,
                        OrderStatus.PAYMENT_APPROVED,
                        "PIX-"
                ),
                Arguments.of(
                        new BoletoPaymentProcessor(),
                        PaymentMethod.BOLETO,
                        OrderStatus.WAITING_PAYMENT,
                        "BOLETO-"
                )
        );
    }
}
