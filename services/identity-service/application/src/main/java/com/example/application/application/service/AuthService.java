package com.example.application.application.service;

import com.example.application.application.dto.AuthResult;
import com.example.application.application.dto.LoginRequest;
import com.example.application.application.dto.RegisterRequest;
import com.example.application.application.dto.UserResult;
import com.example.application.application.exception.AppException;
import com.example.application.application.mapper.UserMapper;
import com.example.application.domain.model.UserAccount;
import com.example.application.domain.repository.UserAccountRepository;
import com.example.application.infrastructure.security.JwtService;
import com.example.application.infrastructure.security.TokenBlacklistService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserAccountRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserMapper userMapper;

    public AuthService(
        UserAccountRepository userRepository,
        BCryptPasswordEncoder passwordEncoder,
        JwtService jwtService,
        TokenBlacklistService tokenBlacklistService,
        UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserResult register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername()) || userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(4001, "Username/email already exists");
        }

        String userId = "usr_" + UUID.randomUUID();
        String passwordHash = passwordEncoder.encode(request.getPassword());

        UserAccount user = UserAccount.builder()
            .userId(userId)
            .username(request.getUsername())
            .email(request.getEmail())
            .status("ACTIVE")
            .passwordHash(passwordHash)
            .roles(new ArrayList<>(List.of("USER")))
            .build();

        userRepository.save(user);

        return userMapper.toUserResult(user);
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        UserAccount user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new AppException(4002, "Invalid username or password"));

        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());
        if (!passwordMatches) {
            throw new AppException(4002, "Invalid username or password");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new AppException(4031, "Account is not allowed to access");
        }

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return AuthResult.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn((int) jwtService.getAccessTokenExpirationSeconds())
            .build();
    }

    @Transactional(readOnly = true)
    public UserResult myInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(4004, "Token invalid or missing");
        }

        String username = authentication.getName();
        UserAccount user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AppException(4004, "Token invalid or user not found"));

        return userMapper.toUserResult(user);
    }

    @Transactional
    public void logout(String token) {
        String jti = jwtService.parseAndValidate(token).jti();
        long ttl = jwtService.getExpiration(token);
        tokenBlacklistService.blacklistToken(jti, ttl);
    }
}
