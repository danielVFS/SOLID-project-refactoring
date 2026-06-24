package com.daniel.solidproject.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(
        String customerName,
        String customerEmail,
        String paymentMethod,
        List<Item> items
) {

    public record Item(
            String productName,
            Integer quantity,
            BigDecimal unitPrice
    ) {
    }
}
