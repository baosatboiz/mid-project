package com.example.application.service;

import com.example.application.config.RabbitMqConfig;
import com.example.application.dto.AuthResult;
import com.example.application.dto.RegisterRequest;
import com.example.application.dto.LoginRequest;
import com.example.application.dto.UserResult;
import com.example.application.dto.UserRegistrationEvent;
import com.example.application.dto.VerifyEmailRequest;
import com.example.application.entity.User;
import com.example.application.exception.AppException;
import com.example.application.mapper.UserMapper;
import com.example.application.repository.UserRepository;
import com.example.application.security.JwtService;
import com.example.application.security.TokenBlacklistService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final RabbitTemplate rabbitTemplate;

    public AuthService(
        UserRepository userRepository,
        BCryptPasswordEncoder passwordEncoder,
        JwtService jwtService,
        TokenBlacklistService tokenBlacklistService,
        RabbitTemplate rabbitTemplate
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public UserResult register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername()) || userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(4001, "Username/email already exists");
        }

        String userId = "usr_" + UUID.randomUUID();
        String passwordHash = passwordEncoder.encode(request.getPassword());
        String verificationCode = UUID.randomUUID().toString();

        User user = User.builder()
            .userId(userId)
            .username(request.getUsername())
            .email(request.getEmail())
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .status("PENDING")
            .passwordHash(passwordHash)
            .verificationCode(verificationCode)
            .roles(new ArrayList<>(List.of("USER")))
            .build();

        userRepository.save(user);

        // Publish user registration event to RabbitMQ
        UserRegistrationEvent event = UserRegistrationEvent.builder()
            .email(user.getEmail())
            .username(user.getUsername())
            .verificationCode(verificationCode)
            .build();

        rabbitTemplate.convertAndSend(
            RabbitMqConfig.NOTIFICATION_EXCHANGE,
            RabbitMqConfig.USER_REGISTERED_ROUTING_KEY,
            event
        );

        return UserMapper.toUserResult(user);
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new AppException(4002, "Invalid username or password"));

        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());
        if (!passwordMatches) {
            throw new AppException(4002, "Invalid username or password");
        }

        if (user.getStatus() != null && user.getStatus().equalsIgnoreCase("PENDING")) {
            throw new AppException(4031, "Account email not verified");
        }

        String accessToken = jwtService.generateToken(user);

        return AuthResult.builder()
            .accessToken(accessToken)
            .refreshToken(null)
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
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AppException(4004, "Token invalid or user not found"));

        return UserMapper.toUserResult(user);
    }

    @Transactional
    public void logout(String token) {
        // Get remaining TTL of the token and add it to the blacklist
        long ttl = jwtService.getExpiration(token);
        tokenBlacklistService.blacklistToken(token, ttl);
    }

    @Transactional
    public void verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new AppException(4003, "User not found"));

        if (user.getVerificationCode() == null || !user.getVerificationCode().equals(request.getCode())) {
            throw new AppException(4003, "Invalid verification code");
        }

        user.setStatus("ACTIVE");
        user.setVerificationCode(null); // Clear the code after verification
        userRepository.save(user);
    }
}


