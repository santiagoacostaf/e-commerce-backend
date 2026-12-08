package io.com.ecommercethomas.service.discount;

import io.com.ecommercethomas.model.Order;
import java.math.BigDecimal;
import java.util.Optional;

public interface DiscountStrategy {
    Optional<DiscountResult> apply(Order order);
}
