package com.daniel.solidproject.order.validation;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.entity.PaymentMethod;
import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OrderValidator {

    public PaymentMethod validate(CreateOrderRequest request) {
        if (request == null) {
            throw badRequest("Request body is required");
        }

        if (request.customerName() == null || request.customerName().isBlank()) {
            throw badRequest("Customer name is required");
        }

        if (request.customerEmail() == null || request.customerEmail().isBlank() || !request.customerEmail().contains("@")) {
            throw badRequest("A valid customer email is required");
        }

        if (request.items() == null || request.items().isEmpty()) {
            throw badRequest("Order must contain at least one item");
        }

        for (CreateOrderRequest.Item requestItem : request.items()) {
            validateItem(requestItem);
        }

        return parsePaymentMethod(request.paymentMethod());
    }

    private void validateItem(CreateOrderRequest.Item requestItem) {
        if (requestItem.productName() == null || requestItem.productName().isBlank()) {
            throw badRequest("Product name is required");
        }

        if (requestItem.quantity() == null || requestItem.quantity() <= 0) {
            throw badRequest("Quantity must be greater than zero");
        }

        if (requestItem.unitPrice() == null || requestItem.unitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw badRequest("Unit price must be greater than zero");
        }
    }

    private PaymentMethod parsePaymentMethod(String paymentMethod) {
        try {
            return PaymentMethod.valueOf(paymentMethod.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException exception) {
            throw badRequest("Payment method must be CREDIT_CARD, PIX or BOLETO");
        }
    }

    private ResponseStatusException badRequest(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
