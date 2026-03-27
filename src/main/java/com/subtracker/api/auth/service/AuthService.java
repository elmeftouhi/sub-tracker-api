package com.subtracker.api.auth.service;

import com.subtracker.api.auth.dto.AuthResponse;
import com.subtracker.api.auth.dto.LoginRequest;
import com.subtracker.api.auth.dto.RefreshTokenRequest;
import com.subtracker.api.auth.dto.RegisterRequest;
import com.subtracker.api.auth.security.JwtTokenProvider;
import com.subtracker.api.shared.exception.BadRequestException;
import com.subtracker.api.shared.exception.UnauthorizedException;
import com.subtracker.api.user.dto.UserResponse;
import com.subtracker.api.user.entity.Role;
import com.subtracker.api.user.entity.User;
import com.subtracker.api.user.mapper.UserMapper;
import com.subtracker.api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling authentication operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    /**
     * Register a new user.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }
        
        // Create new user
        User user = User.builder()
                .email(request.getEmail().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();
        
        // Assign default role
        user.addRole(Role.ROLE_USER);
        
        // Save user
        user = userRepository.save(user);
        log.info("User registered successfully: {}", user.getId());
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        
        return AuthResponse.of(
                accessToken,
                refreshToken,
                jwtTokenProvider.getJwtExpiration(),
                userMapper.toResponse(user)
        );
    }

    /**
     * Authenticate user and return tokens.
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());
        
        // Authenticate
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase(),
                        request.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        User user = (User) authentication.getPrincipal();
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        
        log.info("User logged in successfully: {}", user.getId());
        
        return AuthResponse.of(
                accessToken,
                refreshToken,
                jwtTokenProvider.getJwtExpiration(),
                userMapper.toResponse(user)
        );
    }

    /**
     * Refresh access token using refresh token.
     */
    @Transactional(readOnly = true)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        
        // Validate refresh token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }
        
        // Extract username and load user
        String email = jwtTokenProvider.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        
        // Generate new tokens
        String newAccessToken = jwtTokenProvider.generateToken(user);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user);
        
        log.info("Token refreshed for user: {}", user.getId());
        
        return AuthResponse.of(
                newAccessToken,
                newRefreshToken,
                jwtTokenProvider.getJwtExpiration(),
                userMapper.toResponse(user)
        );
    }

    /**
     * Get the currently authenticated user.
     */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }
        
        User user = (User) authentication.getPrincipal();
        return userMapper.toResponse(user);
    }
}
