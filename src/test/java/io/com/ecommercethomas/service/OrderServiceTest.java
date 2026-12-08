package io.com.ecommercethomas.service;

import io.com.ecommercethomas.dto.OrderItemRequestDTO;
import io.com.ecommercethomas.dto.OrderItemResponseDTO;
import io.com.ecommercethomas.dto.OrderRequestDTO;
import io.com.ecommercethomas.dto.OrderResponseDTO;
import io.com.ecommercethomas.model.*;
import io.com.ecommercethomas.repository.OrderRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserService userService;
    @Mock
    private ProductService productService;
    @Mock
    private InventoryService inventoryService;
    @Mock
    private DiscountService discountService;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).nombre("Thomas").apellidos("Anderson").correo("neo@matrix.com").build();
        product = Product.builder().id(1L).name("Laptop").price(BigDecimal.valueOf(1000)).build();
        inventory = Inventory.builder().id(1L).producto(product).cantidad(10).build();
    }

    @Test
    void createOrder_Success_FullStock() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 2)), false);

        when(userService.findById(1L)).thenReturn(user);
        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryService.findByProduct(product)).thenReturn(inventory);
        doAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setAppliedDiscounts(List.of("10% descuento de momento"));
            return null;
        }).when(discountService).applyDiscounts(any(Order.class), anyList());
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(100L);
            return o;
        });

        OrderResponseDTO response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(100L, response.getOrderId());
        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertEquals(BigDecimal.valueOf(2000), response.getTotalPrice());
        assertTrue(response.getWarnings().isEmpty());
        assertEquals(1, response.getItems().size());
        assertEquals("Laptop", response.getItems().get(0).getProductName());
        assertEquals(List.of("10% descuento de momento"), response.getAppliedDiscounts());
        
        verify(inventoryService).decreaseStock(product, 2);
    }

    @Test
    void createOrder_PartialStock() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 15)), false);

        inventory.setCantidad(5);

        when(userService.findById(1L)).thenReturn(user);
        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryService.findByProduct(product)).thenReturn(inventory);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(101L);
            return o;
        });

        OrderResponseDTO response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(101L, response.getOrderId());
        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertEquals(BigDecimal.valueOf(5000), response.getTotalPrice());
        assertEquals(1, response.getWarnings().size());
        assertTrue(response.getWarnings().get(0).contains("Stock insuficiente"));
        
        verify(inventoryService).decreaseStock(product, 5);
    }

    @Test
    void createOrder_NoStock_Cancelled() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 5)), false);

        inventory.setCantidad(0);

        when(userService.findById(1L)).thenReturn(user);
        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryService.findByProduct(product)).thenReturn(inventory);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(102L);
            return o;
        });

        OrderResponseDTO response = orderService.createOrder(request);

        assertEquals(OrderStatus.CANCELLED, response.getStatus());
        assertEquals(BigDecimal.ZERO, response.getTotalPrice());
        // El mensaje tiene "Sin stock para Laptop" y luego "No se pudo procesar..."
        assertTrue(response.getWarnings().stream().anyMatch(w -> w.contains("agotadas")));
        
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrder_MultipleItems_OneSuccessOneNoStock() {
        Product product2 = Product.builder().id(2L).name("Mouse").price(BigDecimal.valueOf(50)).build();
        Inventory inventory2 = Inventory.builder().id(2L).producto(product2).cantidad(0).build();

        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(
                    new OrderItemRequestDTO(1L, 2),
                    new OrderItemRequestDTO(2L, 1)
                ), false);

        when(userService.findById(1L)).thenReturn(user);
        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(productService.findById(2L)).thenReturn(Optional.of(product2));
        when(inventoryService.findByProduct(product)).thenReturn(inventory);
        when(inventoryService.findByProduct(product2)).thenReturn(inventory2);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(103L);
            return o;
        });

        OrderResponseDTO response = orderService.createOrder(request);

        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertEquals(1, response.getWarnings().size());
        assertTrue(response.getWarnings().get(0).contains("Sin stock para Mouse"));
        assertEquals(BigDecimal.valueOf(2000), response.getTotalPrice());
    }

    @Test
    void findAll_ShouldReturnAllOrders() {
        Order order = Order.builder()
                .id(1L)
                .user(user)
                .status(OrderStatus.CONFIRMED)
                .totalPrice(BigDecimal.valueOf(2000))
                .shippingAddress("Nebuchadnezzar")
                .build();

        List<Order> orders = List.of(order);

        when(orderRepository.findAll()).thenReturn(orders);

        List<Order> result = orderService.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(order, result.get(0));
        assertEquals(OrderStatus.CONFIRMED, result.get(0).getStatus());

        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void findById_WhenOrderExists_ShouldReturnOrder() {
        Order order = Order.builder()
                .id(1L)
                .user(user)
                .status(OrderStatus.CONFIRMED)
                .totalPrice(BigDecimal.valueOf(2000))
                .shippingAddress("Nebuchadnezzar")
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Order result = orderService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(user, result.getUser());
        assertEquals(OrderStatus.CONFIRMED, result.getStatus());
        assertEquals(BigDecimal.valueOf(2000), result.getTotalPrice());

        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenOrderDoesNotExist_ShouldThrowException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.findById(99L)
        );

        assertEquals("Orden no encontrada con id: 99", exception.getMessage());

        verify(orderRepository, times(1)).findById(99L);
    }

    @Test
    void findByUserId_ShouldReturnOrdersForUser() {
        Order order = Order.builder()
                .id(1L)
                .user(user)
                .status(OrderStatus.CONFIRMED)
                .totalPrice(BigDecimal.valueOf(2000))
                .shippingAddress("Nebuchadnezzar")
                .build();

        List<Order> userOrders = List.of(order);

        when(userService.findById(1L)).thenReturn(user);
        when(orderRepository.findByUser(user)).thenReturn(userOrders);

        List<Order> result = orderService.findByUserId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(order, result.get(0));
        assertEquals(user, result.get(0).getUser());

        verify(userService, times(1)).findById(1L);
        verify(orderRepository, times(1)).findByUser(user);
    }
}
