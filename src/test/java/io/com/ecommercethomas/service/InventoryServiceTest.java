package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.Inventory;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.InventoryRepository;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Product product;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        product = Product.builder().id(1L).name("Laptop").build();
        inventory = Inventory.builder().id(1L).producto(product).cantidad(10).build();
    }

    private void mockAuth(String email, String role) {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn(email);
        
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);
        
        User user = User.builder().correo(email).role(role).build();
        when(userRepository.findByCorreo(email)).thenReturn(Optional.of(user));
    }

    @Test
    void findByProduct_WhenExists_ShouldReturnInventory() {
        when(inventoryRepository.findByProducto(product)).thenReturn(Optional.of(inventory));

        Inventory result = inventoryService.findByProduct(product);

        assertNotNull(result);
        assertEquals(10, result.getCantidad());
    }

    @Test
    void createInventoryForProduct_ShouldSaveNewInventory() {
        inventoryService.createInventoryForProduct(product, 5);
        verify(inventoryRepository, times(1)).save(any(Inventory.class));
    }

    @Test
    void updateQuantity_WhenUserIsOwner_ShouldUpdateAndSave() {
        inventory.setCreatedBy("vendedor@test.com");
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("vendedor@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            User user = User.builder().correo("vendedor@test.com").role("VENDEDOR").build();
            when(userRepository.findByCorreo("vendedor@test.com")).thenReturn(Optional.of(user));

            Inventory result = inventoryService.updateQuantity(1L, 20);

            assertNotNull(result);
            assertEquals(20, result.getCantidad());
            verify(inventoryRepository, times(1)).save(inventory);
        }
    }

    @Test
    void updateQuantity_WhenUserIsNotOwner_ShouldThrowException() {
        inventory.setCreatedBy("otro@test.com");
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventory));

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("vendedor@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            User user = User.builder().correo("vendedor@test.com").role("VENDEDOR").build();
            when(userRepository.findByCorreo("vendedor@test.com")).thenReturn(Optional.of(user));

            assertThrows(RuntimeException.class, () -> inventoryService.updateQuantity(1L, 20));
            verify(inventoryRepository, never()).save(any());
        }
    }

    @Test
    void findAll_ShouldReturnList() {
        when(inventoryRepository.findAll()).thenReturn(Arrays.asList(inventory));
        List<Inventory> result = inventoryService.findAll();
        assertEquals(1, result.size());
    }

    @Test
    void save_ShouldReturnSavedInventory_WhenUserIsVendedor() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("vendedor@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            User user = User.builder().correo("vendedor@test.com").role("VENDEDOR").build();
            when(userRepository.findByCorreo("vendedor@test.com")).thenReturn(Optional.of(user));

            when(inventoryRepository.save(inventory)).thenReturn(inventory);
            Inventory result = inventoryService.save(inventory);
            assertNotNull(result);
            verify(inventoryRepository, times(1)).save(inventory);
        }
    }

    @Test
    void findByProduct_WhenNotExists_ShouldThrowException() {
        when(inventoryRepository.findByProducto(product)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> inventoryService.findByProduct(product));
    }

    @Test
    void updateQuantity_WhenNotExists_ShouldThrowException() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> inventoryService.updateQuantity(1L, 20));
    }

    @Test
    void decreaseStock_WhenEnoughStock_ShouldDecreaseAndSave() {
        when(inventoryRepository.findByProducto(product)).thenReturn(Optional.of(inventory));
        inventoryService.decreaseStock(product, 5);
        assertEquals(5, inventory.getCantidad());
        verify(inventoryRepository, times(1)).save(inventory);
    }

    @Test
    void decreaseStock_WhenNotEnoughStock_ShouldThrowException() {
        when(inventoryRepository.findByProducto(product)).thenReturn(Optional.of(inventory));
        assertThrows(RuntimeException.class, () -> inventoryService.decreaseStock(product, 15));
    }

    @Test
    void createInventoryForProduct_WithNullQuantity_ShouldSaveWithZero() {
        inventoryService.createInventoryForProduct(product, null);
        verify(inventoryRepository).save(argThat(inv -> inv.getCantidad() == 0));
    }
}
