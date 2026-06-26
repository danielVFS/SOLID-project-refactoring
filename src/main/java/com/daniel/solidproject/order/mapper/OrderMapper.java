package com.daniel.solidproject.order.mapper;

import com.daniel.solidproject.order.calculation.OrderTotalCalculator;
import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.dto.OrderResponse;
import com.daniel.solidproject.order.entity.OrderEntity;
import com.daniel.solidproject.order.entity.OrderItemEntity;
import com.daniel.solidproject.order.entity.OrderStatus;
import com.daniel.solidproject.order.entity.PaymentMethod;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    private final OrderTotalCalculator orderTotalCalculator;

    public OrderMapper(OrderTotalCalculator orderTotalCalculator) {
        this.orderTotalCalculator = orderTotalCalculator;
    }

    public OrderEntity toEntity(
            CreateOrderRequest request,
            PaymentMethod paymentMethod,
            OrderStatus status,
            String paymentAuthorizationCode
    ) {
        OrderEntity order = new OrderEntity();
        order.setCustomerName(request.customerName());
        order.setCustomerEmail(request.customerEmail());
        order.setPaymentMethod(paymentMethod);
        order.setStatus(status);
        order.setTotal(orderTotalCalculator.calculateTotal(request));
        order.setPaymentAuthorizationCode(paymentAuthorizationCode);
        order.setCreatedAt(Instant.now());

        request.items().stream()
                .map(this::toItemEntity)
                .forEach(order::addItem);

        return order;
    }

    public OrderResponse toResponse(OrderEntity order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getPaymentMethod().name(),
                order.getStatus().name(),
                order.getTotal(),
                order.getPaymentAuthorizationCode(),
                order.getCreatedAt(),
                order.getItems().stream()
                        .map(item -> new OrderResponse.Item(
                                item.getId(),
                                item.getProductName(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.getSubtotal()
                        ))
                        .toList()
        );
    }

    private OrderItemEntity toItemEntity(CreateOrderRequest.Item requestItem) {
        OrderItemEntity item = new OrderItemEntity();
        item.setProductName(requestItem.productName());
        item.setQuantity(requestItem.quantity());
        item.setUnitPrice(requestItem.unitPrice());
        item.setSubtotal(orderTotalCalculator.calculateSubtotal(requestItem));
        return item;
    }
}
