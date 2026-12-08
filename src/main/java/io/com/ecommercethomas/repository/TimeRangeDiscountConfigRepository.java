package io.com.ecommercethomas.repository;

import io.com.ecommercethomas.model.TimeRangeDiscountConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TimeRangeDiscountConfigRepository extends JpaRepository<TimeRangeDiscountConfig, Long> {
    Optional<TimeRangeDiscountConfig> findFirstByActiveTrue();
}
