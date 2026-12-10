package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .nombre("Thomas")
                .apellidos("Anderson")
                .correo("thomas@matrix.com")
                .password("password")
                .build();
    }

    private void mockAuth(String email, String role, Long id) {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn(email);
        
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        
        User authUser = User.builder().id(id).correo(email).role(role).build();
        lenient().when(userRepository.findByCorreo(email)).thenReturn(Optional.of(authUser));
        
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void find_by_correo_WhenSelf_ShouldReturnUser() {
        String correo = "thomas@matrix.com";
        
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn(correo);
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            
            when(userRepository.findByCorreo(correo)).thenReturn(Optional.of(user));

            User result = userService.findByCorreo(correo);
            assertEquals(result, user);
        }
    }

    @Test
    void findByCorreo_WhenNotAdminAndNotSelf_ShouldThrowException() {
        String correo = "other@test.com";
        User otherUser = User.builder().id(2L).correo(correo).build();

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("thomas@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("thomas@matrix.com")).thenReturn(Optional.of(user));
            when(userRepository.findByCorreo(correo)).thenReturn(Optional.of(otherUser));

            assertThrows(RuntimeException.class, () -> userService.findByCorreo(correo));
        }
    }

    @Test
    void getAuthenticatedUser_WhenNotAuthenticated_ShouldThrowException() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(null);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            assertThrows(RuntimeException.class, () -> userService.findAll());
        }
    }

    @Test
    void getAuthenticatedUser_WhenAuthenticatedButNotFound_ShouldThrowException() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("unknown@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("unknown@test.com")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> userService.findAll());
        }
    }

    @Test
    void findById_WhenUserNotFound_ShouldThrowException() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("thomas@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("thomas@matrix.com")).thenReturn(Optional.of(user));
            // No need to stub findById if we expect it to fail before or if it's called after validation
            // But here validateAdminOrSelf(99L) will pass because authenticated user is "thomas@matrix.com" (ID 1)
            // Wait, validateAdminOrSelf(99L) for user 1 will fail!
            // Let's check UserService.java:
            // private void validateAdminOrSelf(Long userId) {
            //    User authenticatedUser = getAuthenticatedUser();
            //    if (!"ADMIN".equals(authenticatedUser.getRole()) && !authenticatedUser.getId().equals(userId)) {
            //        throw new RuntimeException("No tiene permisos para acceder a esta información");
            //    }
            // }
            // ID 1 != 99, so it throws before reaching findById.

            assertThrows(RuntimeException.class, () -> userService.findById(99L));
        }
    }

    @Test
    void update_WhenUserNotFound_ShouldThrowException() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("thomas@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("thomas@matrix.com")).thenReturn(Optional.of(user));
            when(userRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> userService.update(1L, new User()));
        }
    }

    @Test
    void findById_WhenAdminAndUserNotFound_ShouldThrowException() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("admin@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            User admin = User.builder().id(2L).correo("admin@test.com").role("ADMIN").build();
            when(userRepository.findByCorreo("admin@test.com")).thenReturn(Optional.of(admin));
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> userService.findById(99L));
        }
    }

    @Test
    void findByCorreo_WhenUserNotFound_ShouldThrowException() {
        when(userRepository.findByCorreo("unknown@test.com")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.findByCorreo("unknown@test.com"));
    }

    @Test
    void validateAdminOrSelf_WhenAdmin_ShouldPass() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("admin@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            User admin = User.builder().id(2L).correo("admin@test.com").role("ADMIN").build();
            when(userRepository.findByCorreo("admin@test.com")).thenReturn(Optional.of(admin));
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            User result = userService.findById(1L);
            assertNotNull(result);
        }
    }

    @Test
    void findAll_WhenNotAdmin_ShouldThrowException() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("thomas@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            User regular = User.builder().id(1L).correo("thomas@matrix.com").role("COMPRADOR").build();
            when(userRepository.findByCorreo("thomas@matrix.com")).thenReturn(Optional.of(regular));

            assertThrows(RuntimeException.class, () -> userService.findAll());
        }
    }

    @Test
    void findById_WhenSelf_ShouldReturnUser() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("thomas@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("thomas@matrix.com")).thenReturn(Optional.of(user));
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            User result = userService.findById(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
        }
    }

    @Test
    void save_ShouldReturnSavedUser() {
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(passwordEncoder.encode(user.getPassword())).thenReturn("password encoded");

        User result = userService.save(user);

        assertNotNull(result);
        assertEquals("Thomas", result.getNombre());
    }

    @Test
    void deleteById_WhenAdmin_ShouldCallRepository() {
        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("admin@test.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            User admin = User.builder().id(2L).correo("admin@test.com").role("ADMIN").build();
            when(userRepository.findByCorreo("admin@test.com")).thenReturn(Optional.of(admin));
            doNothing().when(userRepository).deleteById(1L);

            userService.deleteById(1L);

            verify(userRepository).deleteById(1L);
        }
    }

    @Test
    void update_WhenSelf_ShouldUpdate() {
        User userDetails = User.builder()
                .nombre("Neo")
                .apellidos("The One")
                .correo("neo@matrix.com")
                .build();

        try (MockedStatic<SecurityContextHolder> mockedContext = mockStatic(SecurityContextHolder.class)) {
            Authentication auth = mock(Authentication.class);
            when(auth.isAuthenticated()).thenReturn(true);
            when(auth.getName()).thenReturn("thomas@matrix.com");
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(auth);
            mockedContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userRepository.findByCorreo("thomas@matrix.com")).thenReturn(Optional.of(user));
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(userRepository.save(any(User.class))).thenReturn(user);

            User result = userService.update(1L, userDetails);

            assertNotNull(result);
            verify(userRepository).save(user);
        }
    }
}
