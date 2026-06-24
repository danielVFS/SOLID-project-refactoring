package com.daniel.solidproject.order.controller;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.dto.OrderResponse;
import com.daniel.solidproject.order.entity.OrderEntity;
import com.daniel.solidproject.order.entity.OrderItemEntity;
import com.daniel.solidproject.order.entity.OrderStatus;
import com.daniel.solidproject.order.entity.PaymentMethod;
import com.daniel.solidproject.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@RequestBody CreateOrderRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        if (request.customerName() == null || request.customerName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer name is required");
        }

        if (request.customerEmail() == null || request.customerEmail().isBlank() || !request.customerEmail().contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid customer email is required");
        }

        if (request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order must contain at least one item");
        }

        PaymentMethod paymentMethod;
        try {
            paymentMethod = PaymentMethod.valueOf(request.paymentMethod().trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment method must be CREDIT_CARD, PIX or BOLETO");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItemEntity> items = new ArrayList<>();

        for (CreateOrderRequest.Item requestItem : request.items()) {
            if (requestItem.productName() == null || requestItem.productName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product name is required");
            }

            if (requestItem.quantity() == null || requestItem.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
            }

            if (requestItem.unitPrice() == null || requestItem.unitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unit price must be greater than zero");
            }

            BigDecimal subtotal = requestItem.unitPrice().multiply(BigDecimal.valueOf(requestItem.quantity()));
            total = total.add(subtotal);

            OrderItemEntity item = new OrderItemEntity();
            item.setProductName(requestItem.productName());
            item.setQuantity(requestItem.quantity());
            item.setUnitPrice(requestItem.unitPrice());
            item.setSubtotal(subtotal);
            items.add(item);
        }

        String paymentAuthorizationCode;
        OrderStatus status;
        if (paymentMethod == PaymentMethod.CREDIT_CARD) {
            paymentAuthorizationCode = "CARD-" + UUID.randomUUID();
            status = OrderStatus.PAYMENT_APPROVED;
        } else if (paymentMethod == PaymentMethod.PIX) {
            paymentAuthorizationCode = "PIX-" + UUID.randomUUID();
            status = OrderStatus.PAYMENT_APPROVED;
        } else if (paymentMethod == PaymentMethod.BOLETO) {
            paymentAuthorizationCode = "BOLETO-" + UUID.randomUUID();
            status = OrderStatus.WAITING_PAYMENT;
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported payment method");
        }

        OrderEntity order = new OrderEntity();
        order.setCustomerName(request.customerName());
        order.setCustomerEmail(request.customerEmail());
        order.setPaymentMethod(paymentMethod);
        order.setStatus(status);
        order.setTotal(total);
        order.setPaymentAuthorizationCode(paymentAuthorizationCode);
        order.setCreatedAt(Instant.now());

        for (OrderItemEntity item : items) {
            order.addItem(item);
        }

        OrderEntity savedOrder = orderRepository.save(order);

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getCustomerName(),
                savedOrder.getCustomerEmail(),
                savedOrder.getPaymentMethod().name(),
                savedOrder.getStatus().name(),
                savedOrder.getTotal(),
                savedOrder.getPaymentAuthorizationCode(),
                savedOrder.getCreatedAt(),
                savedOrder.getItems().stream()
                        .map(savedItem -> new OrderResponse.Item(
                                savedItem.getId(),
                                savedItem.getProductName(),
                                savedItem.getQuantity(),
                                savedItem.getUnitPrice(),
                                savedItem.getSubtotal()
                        ))
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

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
}
