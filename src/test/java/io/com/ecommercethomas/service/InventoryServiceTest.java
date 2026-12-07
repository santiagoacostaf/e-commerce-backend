package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.Inventory;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Product product;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        product = Product.builder().id(1L).name("Laptop").build();
        inventory = Inventory.builder().id(1L).producto(product).cantidad(10).build();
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
    void updateQuantity_WhenExists_ShouldUpdateAndSave() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);

        Inventory result = inventoryService.updateQuantity(1L, 20);

        assertNotNull(result);
        assertEquals(20, result.getCantidad());
        verify(inventoryRepository, times(1)).save(inventory);
    }
}
