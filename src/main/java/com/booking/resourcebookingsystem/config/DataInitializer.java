package com.booking.resourcebookingsystem.config;

import com.booking.resourcebookingsystem.entity.Role;
import com.booking.resourcebookingsystem.entity.User;
import com.booking.resourcebookingsystem.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            if (!userRepository.existsByUsername("testuser")) {
                userRepository.save(new User(
                        "testuser",
                        passwordEncoder.encode("test123"),
                        "testuser@example.com",
                        Role.USER
                ));
            }

            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(new User(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        "admin@example.com",
                        Role.ADMIN
                ));
            }
        };
    }
}
