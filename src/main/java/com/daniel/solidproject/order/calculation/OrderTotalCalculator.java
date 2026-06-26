package com.daniel.solidproject.order.calculation;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class OrderTotalCalculator {

    public BigDecimal calculateTotal(CreateOrderRequest request) {
        return request.items().stream()
                .map(this::calculateSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateSubtotal(CreateOrderRequest.Item item) {
        return item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()));
    }
}
