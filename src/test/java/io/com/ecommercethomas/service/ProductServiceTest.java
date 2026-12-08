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
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void update_WhenProductExists_ShouldUpdateAndReturnProduct() {
        Product productDetails = Product.builder()
                .name("Updated Laptop")
                .description("Updated Gaming Laptop")
                .price(new BigDecimal("1800.00"))
                .category("Updated Technology")
                .stock(15)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.update(1L, productDetails);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Updated Laptop");
        assertThat(result.getDescription()).isEqualTo("Updated Gaming Laptop");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("1800.00"));
        assertThat(result.getCategory()).isEqualTo("Updated Technology");
        assertThat(result.getStock()).isEqualTo(15);

        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void update_WhenProductDoesNotExist_ShouldThrowException() {
        Product productDetails = Product.builder()
                .name("Updated Laptop")
                .description("Updated Gaming Laptop")
                .price(new BigDecimal("1800.00"))
                .category("Updated Technology")
                .stock(15)
                .build();

        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> productService.update(99L, productDetails)
        );

        assertThat(exception.getMessage()).isEqualTo("Product not found with id: 99");

        verify(productRepository, times(1)).findById(99L);
        verify(productRepository, never()).save(any(Product.class));
    }
}
