package io.com.ecommercethomas.service;

import io.com.ecommercethomas.dto.OrderItemRequestDTO;
import io.com.ecommercethomas.dto.OrderItemResponseDTO;
import io.com.ecommercethomas.dto.OrderRequestDTO;
import io.com.ecommercethomas.dto.OrderResponseDTO;
import io.com.ecommercethomas.model.*;
import io.com.ecommercethomas.repository.OrderRepository;
import io.com.ecommercethomas.repository.UserRepository;
import io.com.ecommercethomas.service.discount.DiscountStrategy;
import io.com.ecommercethomas.service.discount.FrequentCustomerDiscountStrategy;
import io.com.ecommercethomas.service.discount.RandomDiscountStrategy;
import io.com.ecommercethomas.service.discount.TimeRangeDiscountStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private final DiscountService discountService;
    private final FrequentCustomerDiscountStrategy frequentCustomerDiscountStrategy;
    private final RandomDiscountStrategy randomDiscountStrategy;
    private final TimeRangeDiscountStrategy timeRangeDiscountStrategy;
    private final UserRepository userRepository;

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String email = auth.getName();
        return userRepository.findByCorreo(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found: " + email));
    }

    private void validateAdmin() {
        User user = getAuthenticatedUser();
        if (!"ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Only ADMIN can perform this action");
        }
    }

    private void validateAdminOrOwner(Order order) {
        User user = getAuthenticatedUser();
        if (!"ADMIN".equals(user.getRole()) && !order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("No tiene permisos para ver esta orden");
        }
    }

    private void validateAdminOrSelf(Long userId) {
        User authenticatedUser = getAuthenticatedUser();
        if (!"ADMIN".equals(authenticatedUser.getRole()) && !authenticatedUser.getId().equals(userId)) {
            throw new RuntimeException("No tiene permisos para realizar esta acción para otro usuario");
        }
    }

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        validateAdminOrSelf(request.getUserId());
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
            List<DiscountStrategy> discountStrategies = new ArrayList<>();
            // Si el usuario seleccionó una orden aleatoría
            if(request.getRandomOrder()) {
                discountStrategies.add(randomDiscountStrategy);
            }
            discountStrategies.add(frequentCustomerDiscountStrategy);
            discountStrategies.add(timeRangeDiscountStrategy);
            // Aplicar descuentos antes de guardar
            discountService.applyDiscounts(order, discountStrategies);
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
                .appliedDiscounts(savedOrder.getAppliedDiscounts())
                .build();
    }

    public List<Order> findAll() {
        validateAdmin();
        return orderRepository.findAll();
    }

    public Order findById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con id: " + id));
        validateAdminOrOwner(order);
        return order;
    }

    public List<Order> findByUserId(Long userId) {
        validateAdminOrSelf(userId);
        User user = userService.findById(userId);
        return orderRepository.findByUser(user);
    }
}
