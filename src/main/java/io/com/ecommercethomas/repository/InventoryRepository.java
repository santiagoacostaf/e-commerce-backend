package io.com.ecommercethomas.repository;

import io.com.ecommercethomas.model.Inventory;
import io.com.ecommercethomas.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProducto(Product producto);
}
