package io.com.ecommercethomas.repository;

import io.com.ecommercethomas.model.Order;
import io.com.ecommercethomas.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
}
