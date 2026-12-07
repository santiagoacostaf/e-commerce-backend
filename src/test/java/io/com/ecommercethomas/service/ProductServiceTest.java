package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Gaming Laptop")
                .price(new BigDecimal("1500.00"))
                .category("Technology")
                .stock(10)
                .build();
    }

    @Test
    void findAll_ShouldReturnList() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(product));
        
        List<Product> result = productService.findAll();
        
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Laptop");
    }

    @Test
    void findById_ShouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        
        Optional<Product> result = productService.findById(1L);
        
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Laptop");
    }

    @Test
    void save_ShouldReturnSavedProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(product);
        doNothing().when(inventoryService).createInventoryForProduct(product, product.getStock());

        Product result = productService.save(product);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Laptop");
        verify(inventoryService, times(1)).createInventoryForProduct(product, product.getStock());
    }

    @Test
    void deleteById_ShouldCallRepository() {
        doNothing().when(productRepository).deleteById(1L);
        
        productService.deleteById(1L);
        
        verify(productRepository, times(1)).deleteById(1L);
    }
}
