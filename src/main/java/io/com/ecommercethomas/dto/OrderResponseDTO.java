package io.com.ecommercethomas.dto;

import io.com.ecommercethomas.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDTO {

    private Long orderId;
    private Long userId;
    private String shippingAddress;
    private BigDecimal totalPrice;
    private OrderStatus status;

    @Builder.Default
    private List<String> warnings = new ArrayList<>();

    @Builder.Default
    private List<OrderItemResponseDTO> items = new ArrayList<>();

    @Builder.Default
    private List<String> appliedDiscounts = new ArrayList<>();
}
