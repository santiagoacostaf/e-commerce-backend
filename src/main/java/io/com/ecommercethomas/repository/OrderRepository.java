package io.com.ecommercethomas.repository;

import io.com.ecommercethomas.dto.TopUserDTO;
import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.user = :user AND o.status = 'CONFIRMED'")
    long countConfirmedOrdersByUser(User user);

    @Query(value = "SELECT user_id FROM (" +
            "  SELECT user_id, COUNT(id) as order_count " +
            "  FROM orders " +
            "  WHERE status = 'CONFIRMED' " +
            "  GROUP BY user_id" +
            ") as user_counts " +
            "WHERE order_count >= (" +
            "  SELECT MIN(order_count) FROM (" +
            "    SELECT COUNT(id) as order_count " +
            "    FROM orders " +
            "    WHERE status = 'CONFIRMED' " +
            "    GROUP BY user_id " +
            "    ORDER BY order_count DESC " +
            "    LIMIT :limit" +
            "  ) as top_counts" +
            ")", nativeQuery = true)
    List<Long> findTopFrequentUserIds(int limit);

    @Query("SELECT new io.com.ecommercethomas.dto.TopUserDTO(u.id, u.correo, u.nombre, u.apellidos) " +
            "FROM OrderItem oi " +
            "JOIN oi.order o " +
            "JOIN o.user u " +
            "GROUP BY u.id, u.correo, u.nombre, u.apellidos " +
            "ORDER BY COUNT(o.id) DESC")
    List<TopUserDTO> findTopFrequentCustomers(Pageable pageable);
}
