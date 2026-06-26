package com.daniel.solidproject.order.service;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.dto.OrderResponse;
import com.daniel.solidproject.order.entity.OrderEntity;
import com.daniel.solidproject.order.entity.OrderStatus;
import com.daniel.solidproject.order.entity.PaymentMethod;
import com.daniel.solidproject.order.mapper.OrderMapper;
import com.daniel.solidproject.order.repository.OrderRepository;
import com.daniel.solidproject.order.validation.OrderValidator;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderValidator orderValidator;
    private final OrderMapper orderMapper;

    public OrderService(
            OrderRepository orderRepository,
            OrderValidator orderValidator,
            OrderMapper orderMapper
    ) {
        this.orderRepository = orderRepository;
        this.orderValidator = orderValidator;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        PaymentMethod paymentMethod = orderValidator.validate(request);
        PaymentResult paymentResult = processPayment(paymentMethod);

        OrderEntity order = orderMapper.toEntity(
                request,
                paymentMethod,
                paymentResult.status(),
                paymentResult.authorizationCode()
        );

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        return orderMapper.toResponse(order);
    }

    private PaymentResult processPayment(PaymentMethod paymentMethod) {
        if (paymentMethod == PaymentMethod.CREDIT_CARD) {
            return new PaymentResult(OrderStatus.PAYMENT_APPROVED, "CARD-" + UUID.randomUUID());
        } else if (paymentMethod == PaymentMethod.PIX) {
            return new PaymentResult(OrderStatus.PAYMENT_APPROVED, "PIX-" + UUID.randomUUID());
        } else if (paymentMethod == PaymentMethod.BOLETO) {
            return new PaymentResult(OrderStatus.WAITING_PAYMENT, "BOLETO-" + UUID.randomUUID());
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported payment method");
    }

    private record PaymentResult(OrderStatus status, String authorizationCode) {
    }
}
