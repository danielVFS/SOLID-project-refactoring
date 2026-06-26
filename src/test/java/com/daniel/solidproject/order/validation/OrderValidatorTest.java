package com.daniel.solidproject.order.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.entity.PaymentMethod;
import com.daniel.solidproject.order.fixtures.OrderRequestFixture;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@DisplayName("Order validator tests")
class OrderValidatorTest {

    private final OrderValidator validator = new OrderValidator();

    @Test
    void validate_shouldReturnPaymentMethod_whenRequestIsValid() {
        PaymentMethod paymentMethod = validator.validate(OrderRequestFixture.validPixOrder());

        assertEquals(PaymentMethod.PIX, paymentMethod);
    }

    @Test
    void validate_shouldThrowBadRequest_whenRequestIsNull() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> validator.validate(null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void validate_shouldThrowBadRequest_whenItemsAreEmpty() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> validator.validate(OrderRequestFixture.orderWithoutItems())
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void validate_shouldThrowBadRequest_whenQuantityIsInvalid() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> validator.validate(OrderRequestFixture.orderWithInvalidQuantity())
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void validate_shouldThrowBadRequest_whenPaymentMethodIsUnknown() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> validator.validate(OrderRequestFixture.orderWithUnknownPaymentMethod())
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void validate_shouldThrowBadRequest_whenUnitPriceIsInvalid() {
        CreateOrderRequest request = new CreateOrderRequest(
                "Ada Lovelace",
                "ada@example.com",
                "PIX",
                List.of(new CreateOrderRequest.Item("SOLID Workshop", 1, BigDecimal.ZERO))
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> validator.validate(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
