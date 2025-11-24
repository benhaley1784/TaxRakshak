package com.tax.rakshak.config;

import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

/**
 * Initialize database with default admin user if not exists
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // Create default admin if not exists
            if (!userRepository.existsByUsername("admin")) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@taxrakshak.com")
                        .phoneNumber("9999999999")
                        .password(passwordEncoder.encode("Admin@123"))
                        .firstName("System")
                        .lastName("Administrator")
                        .roles(Set.of(User.Role.ADMIN, User.Role.USER))
                        .status(User.UserStatus.ACTIVE)
                        .enabled(true)
                        .otpVerified(true)
                        .accountNonExpired(true)
                        .accountNonLocked(true)
                        .credentialsNonExpired(true)
                        .build();

                User savedAdmin = userRepository.save(admin);
                log.info("Default admin user created - ID: {}, Username: {}", savedAdmin.getId(), savedAdmin.getUsername());
            }
        };
    }
}

