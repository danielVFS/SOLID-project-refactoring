package com.daniel.solidproject.payment;

import com.daniel.solidproject.order.entity.OrderStatus;

public record PaymentResult(OrderStatus status, String authorizationCode) {
}
