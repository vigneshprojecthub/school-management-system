package com.schoolerp.config;

import com.schoolerp.entity.Role;
import com.schoolerp.entity.User;
import com.schoolerp.repository.RoleRepository;
import com.schoolerp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runs on every startup to ensure admin user exists with correct password.
 * Safe to run multiple times — uses INSERT IGNORE logic.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository  userRepository;
    private final RoleRepository  roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureRoles();
        ensureAdminUser();
    }

    private void ensureRoles() {
        for (String name : List.of("TRUST","ADMIN","TEACHER","STAFF","STUDENT","PARENT")) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(Role.builder().name(name).build());
                log.info("Created role: {}", name);
            }
        }
    }

    private void ensureAdminUser() {
        String email    = "admin@school.com";
        String password = "Admin@123";

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

        if (userRepository.findByEmail(email).isEmpty()) {
            User admin = User.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(password))
                    .fullName("School Admin")
                    .phone("9876543210")
                    .active(true)
                    .roles(new HashSet<>(Set.of(adminRole)))
                    .build();
            userRepository.save(admin);
            log.info("Created admin user: {} with password: {}", email, password);
        } else {
            // Update password to ensure it's always correct
            User admin = userRepository.findByEmail(email).get();
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setActive(true);
            if (admin.getRoles().isEmpty()) {
                admin.getRoles().add(adminRole);
            }
            userRepository.save(admin);
            log.info("Admin user verified/updated: {}", email);
        }
    }
}
