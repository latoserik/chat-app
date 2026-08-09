package io.github.latoserik.service;

import io.github.latoserik.dto.LoginRequest;
import io.github.latoserik.dto.TokenPair;
import io.github.latoserik.entity.User;
import io.github.latoserik.exception.InvalidCredentialsException;
import io.github.latoserik.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public TokenPair login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = jwtService.generateAccessToken(user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());

        return new TokenPair(accessToken, refreshToken);
    }
    public String refreshAccessToken(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);

        if (username == null || !jwtService.isTokenValid(refreshToken, username)) {
            throw new InvalidCredentialsException();
        }

        return jwtService.generateAccessToken(username);
    }
}
