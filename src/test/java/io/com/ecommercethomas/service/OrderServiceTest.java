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
                List.of(new OrderItemRequestDTO(1L, 2)));

        when(userService.findById(1L)).thenReturn(user);
        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryService.findByProduct(product)).thenReturn(inventory);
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
        
        verify(inventoryService).decreaseStock(product, 2);
    }

    @Test
    void createOrder_PartialStock() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 15)));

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
                List.of(new OrderItemRequestDTO(1L, 5)));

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
                ));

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
}
