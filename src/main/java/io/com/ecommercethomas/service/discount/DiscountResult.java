package io.com.ecommercethomas.service.discount;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class DiscountResult {
    private final String name;
    private final BigDecimal amount;
}
