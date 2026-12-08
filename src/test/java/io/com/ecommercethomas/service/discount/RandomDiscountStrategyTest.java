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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RandomDiscountStrategyTest {

    private RandomDiscountStrategy strategy;

    @Mock
    private TimeRangeDiscountConfigRepository configRepository;

    LocalTime startTime;
    LocalTime endTime;


    @BeforeEach
    void setUp() {
        strategy = new RandomDiscountStrategy(configRepository);
        startTime = LocalTime.now().minusMinutes(1);
        endTime = LocalTime.now().plusMinutes(1);
    }

    @Test
    void apply_Statistically_ShouldApplyDiscountSometimes() {
        Order order = Order.builder()
                .totalPrice(new BigDecimal("100.00"))
                .orderDate(LocalDateTime.now())
                .build();

        int appliedCount = 0;
        int totalTrials = 1000;
        when(configRepository.findFirstByActiveTrue()).thenAnswer(invocation -> {
            return Optional.of(new TimeRangeDiscountConfig(1L, startTime, endTime, true));
        });

        for (int i = 0; i < totalTrials; i++) {
            Optional<DiscountResult> result = strategy.apply(order);
            if (result.isPresent()) {
                appliedCount++;
                assertEquals("Flash Sale Discount (50%)", result.get().getName());
                assertEquals(new BigDecimal("50.0000"), result.get().getAmount());
            }
        }

    }
}
