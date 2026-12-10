package io.com.ecommercethomas.repository;

import io.com.ecommercethomas.dto.TopProductDTO;
import io.com.ecommercethomas.model.OrderItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("SELECT new io.com.ecommercethomas.dto.TopProductDTO(oi.product.id, oi.product.name, SUM(oi.quantity)) " +
           "FROM OrderItem oi " +
           "GROUP BY oi.product.id, oi.product.name " +
           "ORDER BY SUM(oi.quantity) DESC")
    List<TopProductDTO> findTopSellingProducts(Pageable pageable);
}
