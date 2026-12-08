package io.com.ecommercethomas.service.discount;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.repository.TimeRangeDiscountConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Random;

@Component
@org.springframework.core.annotation.Order(2)
@RequiredArgsConstructor
public class RandomDiscountStrategy implements DiscountStrategy {

    private final Random random = new Random();
    private final TimeRangeDiscountConfigRepository configRepository;

    @Override
    public Optional<DiscountResult> apply(Order order) {
        return configRepository.findFirstByActiveTrue()
                .flatMap(config -> {
                    LocalTime now = order.getOrderDate().toLocalTime();
                    LocalTime start = config.getStartTime();
                    LocalTime end = config.getEndTime();

                    if (isTimeInRange(now, start, end)) {
                        BigDecimal amount = order.getTotalPrice().multiply(new BigDecimal("0.50"));
                        return Optional.of(new DiscountResult("Flash Sale Discount (50%)", amount));
                    }
                    return Optional.empty();
                });
    }


    private boolean isTimeInRange(LocalTime now, LocalTime start, LocalTime end) {
        if (start.isBefore(end)) {
            return !now.isBefore(start) && !now.isAfter(end);
        } else {
            // Maneja rangos que cruzan la medianoche
            return !now.isBefore(start) || !now.isAfter(end);
        }
    }
}
