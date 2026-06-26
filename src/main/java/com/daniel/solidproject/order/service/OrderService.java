package com.daniel.solidproject.order.service;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.dto.OrderResponse;
import com.daniel.solidproject.order.entity.OrderEntity;
import com.daniel.solidproject.order.entity.PaymentMethod;
import com.daniel.solidproject.order.mapper.OrderMapper;
import com.daniel.solidproject.order.repository.OrderRepository;
import com.daniel.solidproject.order.validation.OrderValidator;
import com.daniel.solidproject.payment.PaymentProcessorFactory;
import com.daniel.solidproject.payment.PaymentResult;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderValidator orderValidator;
    private final OrderMapper orderMapper;
    private final PaymentProcessorFactory paymentProcessorFactory;

    public OrderService(
            OrderRepository orderRepository,
            OrderValidator orderValidator,
            OrderMapper orderMapper,
            PaymentProcessorFactory paymentProcessorFactory
    ) {
        this.orderRepository = orderRepository;
        this.orderValidator = orderValidator;
        this.orderMapper = orderMapper;
        this.paymentProcessorFactory = paymentProcessorFactory;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        PaymentMethod paymentMethod = orderValidator.validate(request);
        PaymentResult paymentResult = paymentProcessorFactory.getProcessor(paymentMethod).process();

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
}
