package com.daniel.solidproject.order;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.fixtures.OrderRequestFixture;
import com.daniel.solidproject.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Order controller integration tests")
class OrderControllerIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
    }

    @Test
    void create_shouldCreateOrder_whenRequestIsValid() throws Exception {
        CreateOrderRequest request = OrderRequestFixture.validPixOrder();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.customerName").value("Ada Lovelace"))
                .andExpect(jsonPath("$.customerEmail").value("ada@example.com"))
                .andExpect(jsonPath("$.paymentMethod").value("PIX"))
                .andExpect(jsonPath("$.status").value("PAYMENT_APPROVED"))
                .andExpect(jsonPath("$.paymentAuthorizationCode", matchesPattern("^PIX-[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.createdAt").isString())
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void create_shouldCalculateTotalAndSubtotals_whenRequestHasMultipleItems() throws Exception {
        CreateOrderRequest request = OrderRequestFixture.validPixOrder();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(339.70))
                .andExpect(jsonPath("$.items[0].productName").value("SOLID Workshop"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPrice").value(149.90))
                .andExpect(jsonPath("$.items[0].subtotal").value(299.80))
                .andExpect(jsonPath("$.items[1].productName").value("Refactoring Guide"))
                .andExpect(jsonPath("$.items[1].quantity").value(1))
                .andExpect(jsonPath("$.items[1].unitPrice").value(39.90))
                .andExpect(jsonPath("$.items[1].subtotal").value(39.90));
    }

    @Test
    void create_shouldRejectOrder_whenItemsAreEmpty() throws Exception {
        CreateOrderRequest request = OrderRequestFixture.orderWithoutItems();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_shouldRejectOrder_whenQuantityIsInvalid() throws Exception {
        CreateOrderRequest request = OrderRequestFixture.orderWithInvalidQuantity();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_shouldRejectOrder_whenPaymentMethodIsUnknown() throws Exception {
        CreateOrderRequest request = OrderRequestFixture.orderWithUnknownPaymentMethod();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findById_shouldReturnOrder_whenOrderExists() throws Exception {
        CreateOrderRequest request = OrderRequestFixture.validPixOrder();
        MvcResult createdOrder = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        long orderId = objectMapper.readTree(createdOrder.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.customerName").value("Ada Lovelace"))
                .andExpect(jsonPath("$.customerEmail").value("ada@example.com"))
                .andExpect(jsonPath("$.paymentMethod").value("PIX"))
                .andExpect(jsonPath("$.status").value("PAYMENT_APPROVED"))
                .andExpect(jsonPath("$.total").value(339.70))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void findById_shouldReturnNotFound_whenOrderDoesNotExist() throws Exception {
        mockMvc.perform(get("/orders/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }
}
