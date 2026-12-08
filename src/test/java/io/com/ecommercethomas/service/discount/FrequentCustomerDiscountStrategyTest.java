package io.com.ecommercethomas.service.discount;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.OrderRepository;
import io.com.ecommercethomas.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FrequentCustomerDiscountStrategyTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FrequentCustomerDiscountStrategy strategy;

    private User user;
    private Order order;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).build();
        order = Order.builder().user(user).totalPrice(new BigDecimal("100.00")).build();
    }

    @Test
    void apply_WhenUserIsFrequent_ShouldReturnDiscount() {
        when(userRepository.count()).thenReturn(100L);
        when(orderRepository.findTopFrequentUserIds(5)).thenReturn(List.of(1L, 2L, 3L));

        Optional<DiscountResult> result = strategy.apply(order);

        assertTrue(result.isPresent());
        assertEquals("Frequent Customer Discount (5%)", result.get().getName());
        assertEquals(new BigDecimal("5.0000"), result.get().getAmount());
    }

    @Test
    void apply_WhenUserIsNotFrequent_ShouldReturnEmpty() {
        when(userRepository.count()).thenReturn(100L);
        when(orderRepository.findTopFrequentUserIds(5)).thenReturn(List.of(2L, 3L));

        Optional<DiscountResult> result = strategy.apply(order);

        assertFalse(result.isPresent());
    }

    @Test
    void apply_WhenNoUsers_ShouldReturnEmpty() {
        when(userRepository.count()).thenReturn(0L);
        Optional<DiscountResult> result = strategy.apply(order);
        assertFalse(result.isPresent());
    }
}
