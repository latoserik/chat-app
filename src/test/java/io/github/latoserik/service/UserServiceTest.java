package io.github.latoserik.service;

import io.github.latoserik.dto.RegisterRequest;
import io.github.latoserik.entity.User;
import io.github.latoserik.exception.UsernameAlreadyExistsException;
import io.github.latoserik.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void register() {
        RegisterRequest request = new RegisterRequest();request.setUsername("erik123");
        request.setPassword("Password1!");

        when(userRepository.existsByUsername("erik123")).thenReturn(false);
        when(passwordEncoder.encode("Password1!")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.register(request);

        assertEquals("erik123", result.getUsername());
        assertEquals("hashedPassword", result.getPassword());
        assertNotNull(result.getCreatedAt());
        verify(userRepository).save(any(User.class));
    }
    @Test
    void register_usernameAlreadyExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("erik123");
        request.setPassword("Password1!");

        when(userRepository.existsByUsername("erik123")).thenReturn(true);

        assertThrows(UsernameAlreadyExistsException.class, () -> userService.register(request));

        verify(userRepository, never()).save(any(User.class));
    }
}