package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String email = auth.getName();
        return userRepository.findByCorreo(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found: " + email));
    }

    private void validateAdmin() {
        User user = getAuthenticatedUser();
        if (!"ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Only ADMIN can perform this action");
        }
    }

    private void validateAdminOrSelf(Long userId) {
        User authenticatedUser = getAuthenticatedUser();
        if (!"ADMIN".equals(authenticatedUser.getRole()) && !authenticatedUser.getId().equals(userId)) {
            throw new RuntimeException("No tiene permisos para acceder a esta información");
        }
    }

    public List<User> findAll() {
        validateAdmin();
        return userRepository.findAll();
    }

    public User findById(Long id) {
        validateAdminOrSelf(id);
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
    }

    public User save(User user) {
        // Registro público o por admin
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User findByCorreo(String correo) {
        User user = userRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con correo: " + correo));
        validateAdminOrSelf(user.getId());
        return user;
    }

    public void deleteById(Long id) {
        validateAdmin();
        userRepository.deleteById(id);
    }

    public User update(Long id, User userDetails) {
        validateAdminOrSelf(id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        user.setNombre(userDetails.getNombre());
        user.setApellidos(userDetails.getApellidos());
        user.setCorreo(userDetails.getCorreo());
        user.setRole(userDetails.getRole());
        return userRepository.save(user);
    }

    public List<User> findByIds(List<Long> ids) {
        validateAdmin();
        return userRepository.findAllById(ids);
    }
}
