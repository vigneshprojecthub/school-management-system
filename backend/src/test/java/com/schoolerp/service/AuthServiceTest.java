package com.schoolerp.service;

import com.schoolerp.dto.request.LoginRequest;
import com.schoolerp.dto.request.RegisterRequest;
import com.schoolerp.entity.*;
import com.schoolerp.exception.BusinessException;
import com.schoolerp.exception.DuplicateResourceException;
import com.schoolerp.repository.*;
import com.schoolerp.security.JwtTokenProvider;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository         userRepository;
    @Mock RoleRepository         roleRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock JwtTokenProvider       jwtTokenProvider;
    @Mock PasswordEncoder        passwordEncoder;
    @Mock AuthenticationManager  authenticationManager;

    @InjectMocks AuthService authService;

    private User testUser;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        adminRole = Role.builder().id(1L).name("ADMIN").build();
        testUser = User.builder()
                .id(1L)
                .email("admin@school.com")
                .passwordHash("$2a$12$hashed")
                .fullName("Test Admin")
                .active(true)
                .roles(new HashSet<>(Set.of(adminRole)))
                .build();
    }

    @Test
    void login_withValidCredentials_returnsTokenMap() {
        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken(testUser, null, testUser.getAuthorities()));
        when(jwtTokenProvider.generateToken(anyString(), anyList(), anyLong()))
                .thenReturn("mock.jwt.token");
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@school.com");
        req.setPassword("Admin@123");

        Map<String, Object> result = authService.login(req);

        assertNotNull(result);
        assertEquals("mock.jwt.token", result.get("accessToken"));
        assertNotNull(result.get("refreshToken"));
        assertNotNull(result.get("user"));

        @SuppressWarnings("unchecked")
        Map<String, Object> userMap = (Map<String, Object>) result.get("user");
        assertEquals("admin@school.com", userMap.get("email"));
    }

    @Test
    void login_withBadCredentials_throwsException() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@school.com");
        req.setPassword("wrong");

        assertThrows(BadCredentialsException.class, () -> authService.login(req));
    }

    @Test
    void register_withNewEmail_createsUser() {
        when(userRepository.existsByEmail("new@school.com")).thenReturn(false);
        when(roleRepository.findByName("TEACHER")).thenReturn(Optional.of(
                Role.builder().id(2L).name("TEACHER").build()));
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$hashed");
        when(userRepository.save(any())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u = User.builder().id(99L).email(u.getEmail()).fullName(u.getFullName())
                    .passwordHash(u.getPasswordHash()).active(true)
                    .roles(u.getRoles()).build();
            return u;
        });
        when(jwtTokenProvider.generateToken(anyString(), anyList(), anyLong()))
                .thenReturn("mock.token");
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RegisterRequest req = new RegisterRequest();
        req.setEmail("new@school.com");
        req.setPassword("Password@123");
        req.setFullName("New Teacher");
        req.setRole("TEACHER");

        Map<String, Object> result = authService.register(req);
        assertNotNull(result.get("accessToken"));
    }

    @Test
    void register_withDuplicateEmail_throwsDuplicateResourceException() {
        when(userRepository.existsByEmail("admin@school.com")).thenReturn(true);

        RegisterRequest req = new RegisterRequest();
        req.setEmail("admin@school.com");
        req.setPassword("Password@123");
        req.setFullName("Duplicate");
        req.setRole("ADMIN");

        assertThrows(DuplicateResourceException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void refresh_withExpiredToken_throwsBusinessException() {
        RefreshToken expiredToken = RefreshToken.builder()
                .token("expired-token")
                .revoked(false)
                .expiresAt(java.time.LocalDateTime.now().minusDays(1))
                .user(testUser)
                .build();

        when(refreshTokenRepository.findByToken("expired-token"))
                .thenReturn(Optional.of(expiredToken));

        assertThrows(BusinessException.class, () -> authService.refresh("expired-token"));
    }

    @Test
    void refresh_withRevokedToken_throwsBusinessException() {
        RefreshToken revokedToken = RefreshToken.builder()
                .token("revoked-token")
                .revoked(true)
                .expiresAt(java.time.LocalDateTime.now().plusDays(7))
                .user(testUser)
                .build();

        when(refreshTokenRepository.findByToken("revoked-token"))
                .thenReturn(Optional.of(revokedToken));

        assertThrows(BusinessException.class, () -> authService.refresh("revoked-token"));
    }

    @Test
    void logout_revokesAllTokensForUser() {
        authService.logout(1L);
        verify(refreshTokenRepository, times(1)).revokeAllByUserId(1L);
    }
}
