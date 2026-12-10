package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.AuditableEntity;
import io.com.ecommercethomas.model.Inventory;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.InventoryRepository;
import io.com.ecommercethomas.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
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

    public List<Inventory> findAll() {
        return inventoryRepository.findAll();
    }

    public Inventory findByProduct(Product product) {
        return inventoryRepository.findByProducto(product)
                .orElseThrow(() -> new RuntimeException("Inventario no encontrado para el producto: " + product.getName()));
    }

    public Inventory save(Inventory inventory) {
        User user = getAuthenticatedUser();
        validateAdminOrVendedor(user);
        return inventoryRepository.save(inventory);
    }

    public void createInventoryForProduct(Product product, Integer initialQuantity) {
        // Este método suele llamarse desde ProductService.save, que ya valida roles.
        // Pero para ser seguros, si se llama directamente:
        Inventory inventory = Inventory.builder()
                .producto(product)
                .cantidad(initialQuantity != null ? initialQuantity : 0)
                .build();
        inventoryRepository.save(inventory);
    }

    public Inventory updateQuantity(Long inventoryId, Integer newQuantity) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventario no encontrado con id: " + inventoryId));
        
        User user = getAuthenticatedUser();
        validateAdminOrVendedor(user);
        validateOwnership(inventory, user);

        inventory.setCantidad(newQuantity);
        return inventoryRepository.save(inventory);
    }

    public void decreaseStock(Product product, Integer quantity) {
        Inventory inventory = findByProduct(product);
        // decreaseStock se usa en OrderService.createOrder por COMPRADORES.
        // No aplicamos validateAdminOrVendedor aquí.
        if (inventory.getCantidad() < quantity) {
            throw new RuntimeException("Stock insuficiente para el producto: " + product.getName());
        }
        inventory.setCantidad(inventory.getCantidad() - quantity);
        inventoryRepository.save(inventory);
    }
}
