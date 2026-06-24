package com.daniel.solidproject.order.fixtures;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import java.math.BigDecimal;
import java.util.List;

public final class OrderRequestFixture {

    private OrderRequestFixture() {
    }

    public static CreateOrderRequest validPixOrder() {
        return new CreateOrderRequest(
                "Ada Lovelace",
                "ada@example.com",
                "PIX",
                List.of(
                        new CreateOrderRequest.Item("SOLID Workshop", 2, new BigDecimal("149.90")),
                        new CreateOrderRequest.Item("Refactoring Guide", 1, new BigDecimal("39.90"))
                )
        );
    }

    public static CreateOrderRequest orderWithoutItems() {
        CreateOrderRequest request = validPixOrder();
        return new CreateOrderRequest(
                request.customerName(),
                request.customerEmail(),
                request.paymentMethod(),
                List.of()
        );
    }

    public static CreateOrderRequest orderWithInvalidQuantity() {
        CreateOrderRequest request = validPixOrder();
        return new CreateOrderRequest(
                request.customerName(),
                request.customerEmail(),
                request.paymentMethod(),
                List.of(new CreateOrderRequest.Item("SOLID Workshop", 0, new BigDecimal("149.90")))
        );
    }

    public static CreateOrderRequest orderWithUnknownPaymentMethod() {
        CreateOrderRequest request = validPixOrder();
        return new CreateOrderRequest(
                request.customerName(),
                request.customerEmail(),
                "CASH",
                request.items()
        );
    }
}
