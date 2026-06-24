package com.daniel.solidproject.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String customerName,
        String customerEmail,
        String paymentMethod,
        String status,
        BigDecimal total,
        String paymentAuthorizationCode,
        Instant createdAt,
        List<Item> items
) {

    public record Item(
            Long id,
            String productName,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {
    }
}
