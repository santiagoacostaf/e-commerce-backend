package io.com.ecommercethomas.service;

import io.com.ecommercethomas.dto.TopProductDTO;
import io.com.ecommercethomas.dto.TopUserDTO;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.OrderItemRepository;
import io.com.ecommercethomas.repository.OrderRepository;
import io.com.ecommercethomas.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReportServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ReportService reportService;

    @Test
    public void getActiveProducts_ShouldReturnActiveProducts() {
        Product p1 = new Product(); p1.setActive(true);
        Product p2 = new Product(); p2.setActive(true);
        when(productRepository.findAllByActiveTrue()).thenReturn(Arrays.asList(p1, p2));

        List<Product> result = reportService.getActiveProducts();

        assertEquals(2, result.size());
        verify(productRepository, times(1)).findAllByActiveTrue();
    }

    @Test
    public void getTopSellingProducts_ShouldReturnTop5() {
        TopProductDTO d1 = new TopProductDTO(1L, "P1", 10L);
        when(orderItemRepository.findTopSellingProducts(any(PageRequest.class)))
                .thenReturn(Arrays.asList(d1));

        List<TopProductDTO> result = reportService.getTopSellingProducts();

        assertEquals(1, result.size());
        verify(orderItemRepository, times(1)).findTopSellingProducts(any(PageRequest.class));
    }

    @Test
    public void getTopFrequentCustomers_ShouldReturnUsers() {
        TopUserDTO u1 = new TopUserDTO();
        TopUserDTO u2 = new TopUserDTO();
        List<TopUserDTO> topUsers = Arrays.asList(u1, u2);
        when(orderRepository.findTopFrequentCustomers(any(PageRequest.class))).thenReturn(topUsers);

        List<TopUserDTO> result = reportService.getTopFrequentCustomers();

        assertEquals(2, result.size());
        verify(orderRepository, times(1)).findTopFrequentCustomers(any(PageRequest.class));
    }
}
