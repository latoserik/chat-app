package io.github.latoserik.service;

import io.github.latoserik.dto.LoginRequest;
import io.github.latoserik.dto.TokenPair;
import io.github.latoserik.entity.User;
import io.github.latoserik.exception.InvalidCredentialsException;
import io.github.latoserik.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void login() {
        LoginRequest request = new LoginRequest();
        request.setUsername("erik123");
        request.setPassword("Password1!");

        User user = new User();
        user.setUsername("erik123");
        user.setPassword("hashedPassword");

        when(userRepository.findByUsername("erik123")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password1!", "hashedPassword")).thenReturn(true);
        when(jwtService.generateAccessToken("erik123")).thenReturn("access-token");
        when(jwtService.generateRefreshToken("erik123")).thenReturn("refresh-token");

        TokenPair result = authService.login(request);

        assertEquals("access-token", result.getAccessToken());
        assertEquals("refresh-token", result.getRefreshToken());
    }

    @Test
    void login_wrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("erik123");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setUsername("erik123");
        user.setPassword("hashedPassword");

        when(userRepository.findByUsername("erik123")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));

        verify(jwtService, never()).generateAccessToken(anyString());
    }
}