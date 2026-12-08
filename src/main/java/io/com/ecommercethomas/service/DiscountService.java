package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.service.discount.DiscountResult;
import io.com.ecommercethomas.service.discount.DiscountStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DiscountService {

    public void applyDiscounts(Order order, List<DiscountStrategy> strategies) {
        BigDecimal subtotal = order.getTotalPrice();
        List<String> discountsNames = new ArrayList<>();
        BigDecimal finalPrice = subtotal;

        for (DiscountStrategy strategy : strategies) {
            Optional<DiscountResult> result = strategy.apply(order);
            if (result.isPresent()) {
                DiscountResult discount = result.get();
                discountsNames.add(discount.getName());
                finalPrice = finalPrice.subtract(discount.getAmount());
                // Importante: Actualizamos el total de la orden temporalmente si las estrategias 
                // necesitan el total actual para calcular el siguiente descuento (ej. acumulativos)
                // En este caso, según el plan, se aplican secuencialmente sobre el subtotal original
                // o el remanente. Re-leamos requerimientos: "se asumirá que se aplican sobre el subtotal de forma secuencial"
                // Lo aplicaré sobre el precio que va quedando.
                order.setTotalPrice(finalPrice);
            }
        }
        
        order.setAppliedDiscounts(discountsNames);
        // Aseguramos que no sea negativo (aunque no debería pasar con los % definidos)
        if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
            order.setTotalPrice(BigDecimal.ZERO);
        } else {
            order.setTotalPrice(finalPrice);
        }
    }
}
