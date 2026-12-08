package io.com.ecommercethomas.service.discount;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@org.springframework.core.annotation.Order(3)
@RequiredArgsConstructor
public class FrequentCustomerDiscountStrategy implements DiscountStrategy {

    private final OrderRepository orderRepository;
    private final io.com.ecommercethomas.repository.UserRepository userRepository;

    @Override
    public Optional<DiscountResult> apply(Order order) {
        long totalUsers = userRepository.count();
        if (totalUsers == 0) return Optional.empty();

        int limit = (int) Math.ceil(totalUsers * 0.05);
        if (limit < 1) limit = 1;

        List<Long> frequentUserIds = orderRepository.findTopFrequentUserIds(limit);

        if (frequentUserIds.contains(order.getUser().getId())) {
            BigDecimal amount = order.getTotalPrice().multiply(new BigDecimal("0.05"));
            return Optional.of(new DiscountResult("Frequent Customer Discount (5%)", amount));
        }

        return Optional.empty();
    }
}
