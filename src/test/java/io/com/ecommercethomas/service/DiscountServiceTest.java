package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.service.discount.DiscountResult;
import io.com.ecommercethomas.service.discount.DiscountStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DiscountServiceTest {

    private DiscountService discountService;
    private DiscountStrategy strategy1;
    private DiscountStrategy strategy2;

    @BeforeEach
    void setUp() {
        strategy1 = order -> Optional.of(new DiscountResult("Disc 1", order.getTotalPrice().multiply(new BigDecimal("0.10"))));
        strategy2 = order -> Optional.of(new DiscountResult("Disc 2", order.getTotalPrice().multiply(new BigDecimal("0.50"))));
        discountService = new DiscountService();
    }

    @Test
    void applyDiscounts_ShouldApplyAllStrategiesSequentially() {
        Order order = Order.builder()
                .totalPrice(new BigDecimal("100.00"))
                .build();

        discountService.applyDiscounts(order, List.of(strategy1, strategy2));

        // Subtotal 100.00
        // Disc 1: 100 * 0.10 = 10.00 -> New Total = 90.00
        // Disc 2: 90 * 0.50 = 45.00 -> New Total = 45.00
        
        assertEquals(new BigDecimal("45.000000"), order.getTotalPrice());
        assertEquals(List.of("Disc 1", "Disc 2"), order.getAppliedDiscounts());
    }

    @Test
    void applyDiscounts_WhenNoDiscounts_ShouldKeepOriginalPrice() {
        discountService = new DiscountService();
        Order order = Order.builder()
                .totalPrice(new BigDecimal("100.00"))
                .build();

        discountService.applyDiscounts(order, List.of(order2 -> Optional.empty()));

        assertEquals(new BigDecimal("100.00"), order.getTotalPrice());
        assertTrue(order.getAppliedDiscounts().isEmpty());
    }
}
