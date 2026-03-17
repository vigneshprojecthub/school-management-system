package com.schoolerp.service;

import com.schoolerp.dto.request.LoginRequest;
import com.schoolerp.dto.request.RegisterRequest;
import com.schoolerp.entity.RefreshToken;
import com.schoolerp.entity.Role;
import com.schoolerp.entity.User;
import com.schoolerp.exception.BusinessException;
import com.schoolerp.exception.DuplicateResourceException;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.RefreshTokenRepository;
import com.schoolerp.repository.RoleRepository;
import com.schoolerp.repository.UserRepository;
import com.schoolerp.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository        userRepository;
    private final RoleRepository        roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider      jwtTokenProvider;
    private final PasswordEncoder       passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-expiration-days:7}")
    private long refreshExpirationDays;

    // ── Login ────────────────────────────────────────────────────────────────

    @Transactional
    public Map<String, Object> login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = (User) auth.getPrincipal();
        return buildTokenResponse(user);
    }

    // ── Register ─────────────────────────────────────────────────────────────

    @Transactional
    public Map<String, Object> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        Role role = roleRepository.findByName(request.getRole().toUpperCase())
                .orElseThrow(() -> new BusinessException("Invalid role: " + request.getRole()));

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .active(true)
                .roles(new HashSet<>(Set.of(role)))
                .build();

        userRepository.save(user);
        return buildTokenResponse(user);
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    @Transactional
    public Map<String, Object> refresh(String refreshTokenStr) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new BusinessException("Invalid refresh token"));

        if (token.isRevoked() || token.isExpired()) {
            throw new BusinessException("Refresh token expired or revoked. Please log in again.");
        }

        User user = token.getUser();
        // rotate: revoke old, issue new
        token.setRevoked(true);
        refreshTokenRepository.save(token);

        return buildTokenResponse(user);
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    // ── Google OAuth user creation / linking ─────────────────────────────────

    @Transactional
    public Map<String, Object> loginOrCreateOAuthUser(String email, String fullName,
                                                       String oauthId, String avatarUrl) {
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            Role studentRole = roleRepository.findByName("STUDENT")
                    .orElseThrow(() -> new EntityNotFoundException("Role STUDENT not found"));

            return userRepository.save(User.builder()
                    .email(email)
                    .fullName(fullName)
                    .avatarUrl(avatarUrl)
                    .oauthProvider("google")
                    .oauthId(oauthId)
                    .active(true)
                    .roles(new HashSet<>(Set.of(studentRole)))
                    .build());
        });

        // link oauth if missing
        if (user.getOauthId() == null) {
            user.setOauthProvider("google");
            user.setOauthId(oauthId);
            userRepository.save(user);
        }

        return buildTokenResponse(user);
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    private Map<String, Object> buildTokenResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        String accessToken  = jwtTokenProvider.generateToken(user.getEmail(), roles, user.getId());
        String refreshToken = createRefreshToken(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("accessToken",  accessToken);
        response.put("refreshToken", refreshToken);
        response.put("tokenType",    "Bearer");
        response.put("user", Map.of(
                "id",       user.getId(),
                "email",    user.getEmail(),
                "fullName", user.getFullName(),
                "roles",    roles,
                "avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : ""
        ));
        return response;
    }

    private String createRefreshToken(User user) {
        String tokenStr = UUID.randomUUID().toString();
        RefreshToken rt = RefreshToken.builder()
                .user(user)
                .token(tokenStr)
                .expiresAt(LocalDateTime.now().plusDays(refreshExpirationDays))
                .revoked(false)
                .build();
        refreshTokenRepository.save(rt);
        return tokenStr;
    }
}
