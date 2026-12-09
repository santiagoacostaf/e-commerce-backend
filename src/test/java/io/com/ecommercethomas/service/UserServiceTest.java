package io.com.ecommercethomas.service;

import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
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

    @Test
    void find_by_correo() {
        String correo = "correro@ejemplo.co";
        User userExample = new User();
        userExample.setCorreo(correo);
        when(userRepository.findByCorreo(correo)).thenReturn(Optional.of(userExample));
        User result =  userService.findByCorreo(correo);
        assertEquals(result, userExample);
    }

    @Test
    void find_by_correo_WhenUserDoesNotExist_ShouldThrowException() {
        String correo = "correro@ejemplo.co";
        User userDetails = User.builder()
                .nombre("Neo")
                .apellidos("The One")
                .correo("neo@matrix.com")
                .build();

        when(userRepository.findByCorreo(correo)).thenReturn( Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.findByCorreo(correo)
        );

        assertNotNull(exception);

        verify(userRepository, times(1)).findByCorreo(correo);
    }

    @Test
    void findAll_ShouldReturnList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(user));

        List<User> result = userService.findAll();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("Thomas", result.get(0).getNombre());
    }

    @Test
    void findById_WhenExists_ShouldReturnUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void findById_WhenNotExists_ShouldThrowException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userService.findById(1L));
    }

    @Test
    void save_ShouldReturnSavedUser() {
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(passwordEncoder.encode(user.getPassword())).thenReturn("password encoded");

        User result = userService.save(user);

        assertNotNull(result);
        assertEquals("Thomas", result.getNombre());
        assertEquals(user.getPassword(), "password encoded");
    }

    @Test
    void deleteById_ShouldCallRepository() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteById(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void update_WhenUserExists_ShouldUpdateAndReturnSavedUser() {
        User userDetails = User.builder()
                .nombre("Neo")
                .apellidos("The One")
                .correo("neo@matrix.com")
                .build();

        User updatedUser = User.builder()
                .id(1L)
                .nombre("Neo")
                .apellidos("The One")
                .correo("neo@matrix.com")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        User result = userService.update(1L, userDetails);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Neo", result.getNombre());
        assertEquals("The One", result.getApellidos());
        assertEquals("neo@matrix.com", result.getCorreo());

        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void update_WhenUserDoesNotExist_ShouldThrowException() {
        User userDetails = User.builder()
                .nombre("Neo")
                .apellidos("The One")
                .correo("neo@matrix.com")
                .build();

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.update(99L, userDetails)
        );

        assertNotNull(exception);

        verify(userRepository, times(1)).findById(99L);
        verify(userRepository, never()).save(any(User.class));
    }
}
