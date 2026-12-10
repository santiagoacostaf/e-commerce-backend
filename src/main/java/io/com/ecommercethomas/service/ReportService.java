package io.com.ecommercethomas.service;

import io.com.ecommercethomas.dto.TopProductDTO;
import io.com.ecommercethomas.dto.TopUserDTO;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.OrderItemRepository;
import io.com.ecommercethomas.repository.OrderRepository;
import io.com.ecommercethomas.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    public List<Product> getActiveProducts() {
        return productRepository.findAllByActiveTrue();
    }

    public List<TopProductDTO> getTopSellingProducts() {
        return orderItemRepository.findTopSellingProducts(PageRequest.of(0, 5));
    }

    public List<TopUserDTO> getTopFrequentCustomers() {
        List<TopUserDTO> users = orderRepository.findTopFrequentCustomers(PageRequest.of(0, 5));
        return users;
    }
}
