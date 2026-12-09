package io.com.ecommercethomas.config;

import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        createIfNotExists("admin@ecommerce.com", "Admin", "System", "admin123", "ADMIN");
        createIfNotExists("vendedor@ecommerce.com", "Vendedor", "Uno", "vendedor123", "VENDEDOR");
        createIfNotExists("comprador@ecommerce.com", "Comprador", "Dos", "comprador123", "COMPRADOR");
    }

    private void createIfNotExists(String email, String nombre, String apellidos, String password, String role) {
        if (userRepository.findAll().stream().noneMatch(u -> u.getCorreo().equals(email))) {
            userRepository.save(User.builder()
                    .nombre(nombre)
                    .apellidos(apellidos)
                    .correo(email)
                    .password(passwordEncoder.encode(password))
                    .role(role)
                    .build());
        }
    }
}
