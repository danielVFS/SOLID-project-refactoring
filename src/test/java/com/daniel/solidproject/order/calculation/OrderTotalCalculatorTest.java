package com.daniel.solidproject.order.calculation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.daniel.solidproject.order.dto.CreateOrderRequest;
import com.daniel.solidproject.order.fixtures.OrderRequestFixture;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Order total calculator tests")
class OrderTotalCalculatorTest {

    private final OrderTotalCalculator calculator = new OrderTotalCalculator();

    @Test
    void calculateTotal_shouldReturnSumOfItemSubtotals_whenRequestHasMultipleItems() {
        CreateOrderRequest request = OrderRequestFixture.validPixOrder();

        BigDecimal total = calculator.calculateTotal(request);

        assertEquals(new BigDecimal("339.70"), total);
    }

    @Test
    void calculateSubtotal_shouldReturnUnitPriceMultipliedByQuantity_whenItemIsProvided() {
        CreateOrderRequest.Item item = new CreateOrderRequest.Item(
                "SOLID Workshop",
                2,
                new BigDecimal("149.90")
        );

        BigDecimal subtotal = calculator.calculateSubtotal(item);

        assertEquals(new BigDecimal("299.80"), subtotal);
    }
}
