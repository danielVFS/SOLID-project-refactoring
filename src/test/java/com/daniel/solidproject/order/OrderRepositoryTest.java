package com.daniel.solidproject.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.daniel.solidproject.order.entity.OrderEntity;
import com.daniel.solidproject.order.entity.OrderItemEntity;
import com.daniel.solidproject.order.entity.OrderStatus;
import com.daniel.solidproject.order.entity.PaymentMethod;
import com.daniel.solidproject.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Order repository tests")
class OrderRepositoryTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
    }

    @Test
    void save_shouldPersistOrderWithItems_whenOrderIsValid() {
        OrderEntity order = new OrderEntity();
        order.setCustomerName("Ada Lovelace");
        order.setCustomerEmail("ada@example.com");
        order.setPaymentMethod(PaymentMethod.PIX);
        order.setStatus(OrderStatus.PAYMENT_APPROVED);
        order.setTotal(new BigDecimal("339.70"));
        order.setPaymentAuthorizationCode("PIX-550e8400-e29b-41d4-a716-446655440000");
        order.setCreatedAt(Instant.parse("2026-06-24T10:00:00Z"));
        order.addItem(item("SOLID Workshop", 2, "149.90", "299.80"));
        order.addItem(item("Refactoring Guide", 1, "39.90", "39.90"));

        OrderEntity savedOrder = orderRepository.saveAndFlush(order);

        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getItems())
                .hasSize(2)
                .allSatisfy(savedItem -> assertThat(savedItem.getId()).isNotNull())
                .allSatisfy(savedItem -> assertThat(savedItem.getOrder()).isEqualTo(savedOrder));
        assertThat(orderRepository.findById(savedOrder.getId()))
                .isPresent()
                .get()
                .satisfies(foundOrder -> {
                    assertThat(foundOrder.getCustomerName()).isEqualTo("Ada Lovelace");
                    assertThat(foundOrder.getCustomerEmail()).isEqualTo("ada@example.com");
                    assertThat(foundOrder.getPaymentMethod()).isEqualTo(PaymentMethod.PIX);
                    assertThat(foundOrder.getStatus()).isEqualTo(OrderStatus.PAYMENT_APPROVED);
                    assertThat(foundOrder.getTotal()).isEqualByComparingTo("339.70");
                    assertThat(foundOrder.getPaymentAuthorizationCode())
                            .isEqualTo("PIX-550e8400-e29b-41d4-a716-446655440000");
                    assertThat(foundOrder.getCreatedAt()).isEqualTo(Instant.parse("2026-06-24T10:00:00Z"));
                    assertThat(foundOrder.getItems())
                            .extracting(OrderItemEntity::getProductName)
                            .containsExactlyInAnyOrder("SOLID Workshop", "Refactoring Guide");
                });
    }

    private static OrderItemEntity item(String productName, int quantity, String unitPrice, String subtotal) {
        OrderItemEntity item = new OrderItemEntity();
        item.setProductName(productName);
        item.setQuantity(quantity);
        item.setUnitPrice(new BigDecimal(unitPrice));
        item.setSubtotal(new BigDecimal(subtotal));
        return item;
    }
}
