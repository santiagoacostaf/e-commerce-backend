package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.AuditableEntity;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.ProductRepository;
import io.com.ecommercethomas.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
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

    private void validateAdminOrVendedor(User user) {
        if (!"ADMIN".equals(user.getRole()) && !"VENDEDOR".equals(user.getRole())) {
            throw new RuntimeException("Only VENDEDOR or ADMIN can perform this action");
        }
    }

    private void validateOwnership(AuditableEntity entity, User user) {
        if ("ADMIN".equals(user.getRole())) {
            return;
        }
        if (entity.getCreatedBy() == null || !entity.getCreatedBy().equals(user.getCorreo())) {
            throw new RuntimeException("Usted no tiene permiso para modificar este recurso");
        }
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional
    public Product save(Product product) {
        User user = getAuthenticatedUser();
        validateAdminOrVendedor(user);
        product.setVendedor(user);

        Product savedProduct = productRepository.save(product);
        inventoryService.createInventoryForProduct(savedProduct, savedProduct.getStock());
        return savedProduct;
    }

    public void deleteById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        User user = getAuthenticatedUser();
        validateOwnership(product, user);
        productRepository.deleteById(id);
    }

    public Product update(Long id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        User user = getAuthenticatedUser();
        validateOwnership(product, user);
        
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setCategory(productDetails.getCategory());
        product.setStock(productDetails.getStock());
        
        return productRepository.save(product);
    }
}
