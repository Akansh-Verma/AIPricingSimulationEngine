package com.pricing.ingestion.config;

import com.pricing.auth.entity.User;
import com.pricing.auth.entity.UserRole;
import com.pricing.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.seed-users.enabled", havingValue = "true")
@RequiredArgsConstructor
public class TestDataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed-users.analyst-username:analyst}")
    private String analystUsername;

    @Value("${app.seed-users.analyst-password:}")
    private String analystPassword;

    @Value("${app.seed-users.admin-username:admin}")
    private String adminUsername;

    @Value("${app.seed-users.admin-password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner initializeTestData() {
        return args -> {
            // Only initialize if running in dev profile or test data doesn't exist
            if (userRepository.findByUsername("analyst").isEmpty()) {
                createTestUsers();
            }
        };
    }

    private void createTestUsers() {
        // Create ANALYST user
        User analyst = User.builder()
                .username(analystUsername)
                .password(passwordEncoder.encode(analystPassword))
                .email("analyst@pricing.com")
                .role(UserRole.ANALYST)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        userRepository.save(analyst);
        log.info("Created test user: analyst");

        // Create ADMIN user
        User admin = User.builder()
                .username(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .email("admin@pricing.com")
                .role(UserRole.ADMIN)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        userRepository.save(admin);
        log.info("Created test user: admin");
    }
}
