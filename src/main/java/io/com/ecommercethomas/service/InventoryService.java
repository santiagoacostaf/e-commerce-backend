package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.Inventory;
import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public List<Inventory> findAll() {
        return inventoryRepository.findAll();
    }

    public Inventory findByProduct(Product product) {
        return inventoryRepository.findByProducto(product)
                .orElseThrow(() -> new RuntimeException("Inventario no encontrado para el producto: " + product.getName()));
    }

    public Inventory save(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    public void createInventoryForProduct(Product product, Integer initialQuantity) {
        Inventory inventory = Inventory.builder()
                .producto(product)
                .cantidad(initialQuantity != null ? initialQuantity : 0)
                .build();
        inventoryRepository.save(inventory);
    }

    public Inventory updateQuantity(Long inventoryId, Integer newQuantity) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventario no encontrado con id: " + inventoryId));
        inventory.setCantidad(newQuantity);
        return inventoryRepository.save(inventory);
    }

    public void decreaseStock(Product product, Integer quantity) {
        Inventory inventory = findByProduct(product);
        if (inventory.getCantidad() < quantity) {
            throw new RuntimeException("Stock insuficiente para el producto: " + product.getName());
        }
        inventory.setCantidad(inventory.getCantidad() - quantity);
        inventoryRepository.save(inventory);
    }
}
