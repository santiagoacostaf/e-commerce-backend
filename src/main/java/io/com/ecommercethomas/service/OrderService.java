package io.com.ecommercethomas.service;

import io.com.ecommercethomas.dto.OrderItemRequestDTO;
import io.com.ecommercethomas.dto.OrderItemResponseDTO;
import io.com.ecommercethomas.dto.OrderRequestDTO;
import io.com.ecommercethomas.dto.OrderResponseDTO;
import io.com.ecommercethomas.model.*;
import io.com.ecommercethomas.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductService productService;
    private final InventoryService inventoryService;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        User user = userService.findById(request.getUserId());
        List<String> warnings = new ArrayList<>();
        
        Order order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .totalPrice(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        List<String> productNames =  new ArrayList<>();
        List<OrderItemResponseDTO> itemResponseDTOs = new ArrayList<>();

        for (OrderItemRequestDTO itemRequest : request.getItems()) {
            Product product = productService.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + itemRequest.getProductId()));

            productNames.add(product.getName());
            Inventory inventory = inventoryService.findByProduct(product);
            int available = inventory.getCantidad();
            int requested = itemRequest.getQuantity();
            int toProcess = 0;

            if (available >= requested) {
                toProcess = requested;
            } else if (available > 0) {
                toProcess = available;
                warnings.add("Stock insuficiente para " + product.getName() + ". Se procesaron solo " + available + " unidades.");
            } else {
                warnings.add("Sin stock para " + product.getName() + ". El item fue omitido.");
                continue;
            }

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(toProcess)
                    .price(product.getPrice())
                    .build();

            order.addItem(orderItem);
            inventoryService.decreaseStock(product, toProcess);
            
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(toProcess)));

            itemResponseDTOs.add(OrderItemResponseDTO.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(toProcess)
                    .price(product.getPrice())
                    .build());
        }

        if (order.getItems().isEmpty()) {
            order.setStatus(OrderStatus.CANCELLED);
            order.setTotalPrice(BigDecimal.ZERO);
            String productNamesAsText = String.join(", ", productNames);
            warnings.add("No se pudo procesar la orden: todas las unidades de (" +productNamesAsText + ") están agotadas.");
        } else {

            order.setTotalPrice(total);
            order.setStatus(OrderStatus.CONFIRMED);
        }
        Order savedOrder = orderRepository.save(order);

        return OrderResponseDTO.builder()
                .orderId(savedOrder.getId())
                .userId(savedOrder.getUser().getId())
                .shippingAddress(savedOrder.getShippingAddress())
                .totalPrice(savedOrder.getTotalPrice())
                .status(savedOrder.getStatus())
                .warnings(warnings)
                .items(itemResponseDTOs)
                .build();
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con id: " + id));
    }

    public List<Order> findByUserId(Long userId) {
        User user = userService.findById(userId);
        return orderRepository.findByUser(user);
    }
}
