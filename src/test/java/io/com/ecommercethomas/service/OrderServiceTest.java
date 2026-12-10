package io.com.ecommercethomas.service;

import io.com.ecommercethomas.dto.OrderItemRequestDTO;
import io.com.ecommercethomas.dto.OrderItemResponseDTO;
import io.com.ecommercethomas.dto.OrderRequestDTO;
import io.com.ecommercethomas.dto.OrderResponseDTO;
import io.com.ecommercethomas.model.*;
import io.com.ecommercethomas.repository.OrderRepository;
import io.com.ecommercethomas.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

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
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).nombre("Thomas").apellidos("Anderson").correo("neo@matrix.com").role("COMPRADOR").build();
        product = Product.builder().id(1L).name("Laptop").price(BigDecimal.valueOf(1000)).build();
        inventory = Inventory.builder().id(1L).producto(product).cantidad(10).build();
    }

    private void mockAuth(String email, String role, Long id) {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn(email);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        
        User authUser = User.builder().id(id).correo(email).role(role).build();
        lenient().when(userRepository.findByCorreo(email)).thenReturn(Optional.of(authUser));
        
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void createOrder_Success_FullStock() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 2)), false);

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("neo@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("neo@matrix.com")).thenReturn(Optional.of(user));
            when(userService.findById(1L)).thenReturn(user);
            when(productService.findById(1L)).thenReturn(Optional.of(product));
            when(inventoryService.findByProduct(product)).thenReturn(inventory);
            doNothing().when(discountService).applyDiscounts(any(Order.class), anyList());
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order o = invocation.getArgument(0);
                o.setId(100L);
                return o;
            });

            OrderResponseDTO response = orderService.createOrder(request);

            assertNotNull(response);
            assertEquals(100L, response.getOrderId());
            assertEquals(OrderStatus.CONFIRMED, response.getStatus());
            verify(inventoryService).decreaseStock(product, 2);
        }
    }

    @Test
    void findAll_ShouldReturnAllOrders_WhenAdmin() {
        Order order = Order.builder().id(1L).user(user).build();
        User admin = User.builder().id(2L).correo("admin@test.com").role("ADMIN").build();

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("admin@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("admin@test.com")).thenReturn(Optional.of(admin));
            when(orderRepository.findAll()).thenReturn(List.of(order));

            List<Order> result = orderService.findAll();

            assertFalse(result.isEmpty());
            verify(orderRepository).findAll();
        }
    }

    @Test
    void findById_WhenOwner_ShouldReturnOrder() {
        Order order = Order.builder().id(1L).user(user).build();

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("neo@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("neo@matrix.com")).thenReturn(Optional.of(user));
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

            Order result = orderService.findById(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
        }
    }

    @Test
    void createOrder_PartialStock_ShouldAddWarnings() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 15)), false);
        inventory.setCantidad(10);

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("neo@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("neo@matrix.com")).thenReturn(Optional.of(user));
            when(userService.findById(1L)).thenReturn(user);
            when(productService.findById(1L)).thenReturn(Optional.of(product));
            when(inventoryService.findByProduct(product)).thenReturn(inventory);
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

            OrderResponseDTO response = orderService.createOrder(request);

            assertNotNull(response);
            assertEquals(1, response.getWarnings().size());
            assertTrue(response.getWarnings().get(0).contains("Stock insuficiente"));
            assertEquals(10, response.getItems().get(0).getQuantity());
        }
    }

    @Test
    void createOrder_NoStock_ShouldCancelOrder() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 5)), false);
        inventory.setCantidad(0);

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("neo@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("neo@matrix.com")).thenReturn(Optional.of(user));
            when(userService.findById(1L)).thenReturn(user);
            when(productService.findById(1L)).thenReturn(Optional.of(product));
            when(inventoryService.findByProduct(product)).thenReturn(inventory);
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

            OrderResponseDTO response = orderService.createOrder(request);

            assertEquals(OrderStatus.CANCELLED, response.getStatus());
            assertTrue(response.getWarnings().get(0).contains("Sin stock"));
        }
    }

    @Test
    void createOrder_ProductNotFound_ShouldThrowException() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(99L, 2)), false);

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("neo@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("neo@matrix.com")).thenReturn(Optional.of(user));
            when(userService.findById(1L)).thenReturn(user);
            when(productService.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> orderService.createOrder(request));
        }
    }

    @Test
    void createOrder_WithRandomDiscount_ShouldApplyDiscounts() {
        OrderRequestDTO request = new OrderRequestDTO(1L, "Nebuchadnezzar", 
                List.of(new OrderItemRequestDTO(1L, 2)), true);

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("neo@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("neo@matrix.com")).thenReturn(Optional.of(user));
            when(userService.findById(1L)).thenReturn(user);
            when(productService.findById(1L)).thenReturn(Optional.of(product));
            when(inventoryService.findByProduct(product)).thenReturn(inventory);
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

            orderService.createOrder(request);

            verify(discountService).applyDiscounts(any(Order.class), anyList());
        }
    }

    @Test
    void findById_NotOwnerAndNotAdmin_ShouldThrowException() {
        Order order = Order.builder().id(1L).user(user).build();
        User otherUser = User.builder().id(2L).correo("other@test.com").role("COMPRADOR").build();

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("other@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("other@test.com")).thenReturn(Optional.of(otherUser));
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

            assertThrows(RuntimeException.class, () -> orderService.findById(1L));
        }
    }

    @Test
    void findAll_ShouldThrowException_WhenNotAdmin() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("neo@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("neo@matrix.com")).thenReturn(Optional.of(user));

            assertThrows(RuntimeException.class, () -> orderService.findAll());
        }
    }

    @Test
    void getAuthenticatedUser_WhenNotAuthenticated_ShouldThrowException() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(null);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            assertThrows(RuntimeException.class, () -> orderService.findAll());
        }
    }
}
