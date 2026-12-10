package io.com.ecommercethomas.config;

import io.com.ecommercethomas.model.Product;
import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.ProductRepository;
import io.com.ecommercethomas.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class JpaAuditingIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @WithMockUser(username = "auditor@test.com")
    void auditingFields_ShouldBePopulated() {
        Product product = Product.builder()
                .name("Audit Product")
                .price(new BigDecimal("100.00"))
                .stock(10)
                .build();

        Product saved = productRepository.save(product);

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("auditor@test.com");
        assertThat(saved.getLastModifiedBy()).isEqualTo("auditor@test.com");
    }

    @Test
    void auditingFields_ShouldBePopulatedWithSystem_WhenNoAuth() {
        Product product = Product.builder()
                .name("System Product")
                .price(new BigDecimal("50.00"))
                .stock(5)
                .build();

        Product saved = productRepository.save(product);

        assertThat(saved.getCreatedBy()).isEqualTo("SYSTEM");
    }
}
