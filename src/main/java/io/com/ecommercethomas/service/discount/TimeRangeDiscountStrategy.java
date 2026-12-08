package io.com.ecommercethomas.service.discount;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.model.TimeRangeDiscountConfig;
import io.com.ecommercethomas.repository.TimeRangeDiscountConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Optional;

@Component
@org.springframework.core.annotation.Order(1)
@RequiredArgsConstructor
public class TimeRangeDiscountStrategy implements DiscountStrategy {

    private final TimeRangeDiscountConfigRepository configRepository;

    @Override
    public Optional<DiscountResult> apply(Order order) {
        return configRepository.findFirstByActiveTrue()
                .flatMap(config -> {
                    LocalTime now = order.getOrderDate().toLocalTime();
                    LocalTime start = config.getStartTime();
                    LocalTime end = config.getEndTime();

                    if (isTimeInRange(now, start, end)) {
                        BigDecimal amount = order.getTotalPrice().multiply(new BigDecimal("0.10"));
                        return Optional.of(new DiscountResult("10% descuento de momento", amount));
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
