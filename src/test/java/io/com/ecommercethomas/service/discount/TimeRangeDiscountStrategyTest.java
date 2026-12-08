package io.com.ecommercethomas.service.discount;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.model.TimeRangeDiscountConfig;
import io.com.ecommercethomas.repository.TimeRangeDiscountConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeRangeDiscountStrategyTest {

    @Mock
    private TimeRangeDiscountConfigRepository configRepository;

    @InjectMocks
    private TimeRangeDiscountStrategy strategy;

    private TimeRangeDiscountConfig config;

    @BeforeEach
    void setUp() {
        config = TimeRangeDiscountConfig.builder()
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(18, 0))
                .active(true)
                .build();
    }

    @Test
    void apply_WhenInTimeRange_ShouldReturnDiscount() {
        when(configRepository.findFirstByActiveTrue()).thenReturn(Optional.of(config));
        Order order = Order.builder()
                .orderDate(LocalDateTime.of(2026, 12, 7, 10, 0))
                .totalPrice(new BigDecimal("100.00"))
                .build();

        Optional<DiscountResult> result = strategy.apply(order);

        assertTrue(result.isPresent());
        assertEquals("10% descuento de momento", result.get().getName());
        assertEquals(new BigDecimal("10.0000"), result.get().getAmount());
    }

    @Test
    void apply_WhenOutOfTimeRange_ShouldReturnEmpty() {
        when(configRepository.findFirstByActiveTrue()).thenReturn(Optional.of(config));
        Order order = Order.builder()
                .orderDate(LocalDateTime.of(2026, 12, 7, 20, 0))
                .totalPrice(new BigDecimal("100.00"))
                .build();

        Optional<DiscountResult> result = strategy.apply(order);

        assertFalse(result.isPresent());
    }

    @Test
    void apply_WhenRangeCrossesMidnight_ShouldWork() {
        config.setStartTime(LocalTime.of(22, 0));
        config.setEndTime(LocalTime.of(6, 0));
        when(configRepository.findFirstByActiveTrue()).thenReturn(Optional.of(config));

        Order order = Order.builder()
                .orderDate(LocalDateTime.of(2026, 12, 7, 23, 0))
                .totalPrice(new BigDecimal("100.00"))
                .build();

        assertTrue(strategy.apply(order).isPresent());

        order.setOrderDate(LocalDateTime.of(2026, 12, 7, 2, 0));
        assertTrue(strategy.apply(order).isPresent());

        order.setOrderDate(LocalDateTime.of(2026, 12, 7, 12, 0));
        assertFalse(strategy.apply(order).isPresent());
    }

    @Test
    void apply_WhenNoActiveConfig_ShouldReturnEmpty() {
        when(configRepository.findFirstByActiveTrue()).thenReturn(Optional.empty());
        Order order = Order.builder()
                .orderDate(LocalDateTime.now())
                .totalPrice(new BigDecimal("100.00"))
                .build();

        Optional<DiscountResult> result = strategy.apply(order);

        assertFalse(result.isPresent());
    }
}
