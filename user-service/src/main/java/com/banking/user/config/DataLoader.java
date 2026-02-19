package com.banking.user.config;

import com.banking.user.entity.User;
import com.banking.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("user1@bank.com").isEmpty()) {
            userRepository.save(new User(null, "user1@bank.com",
                    passwordEncoder.encode("password123"), "Test User One", "9876543210"));
        }
        if (userRepository.findByEmail("user2@bank.com").isEmpty()) {
            userRepository.save(new User(null, "user2@bank.com",
                    passwordEncoder.encode("password123"), "Test User Two", "9876543211"));
        }
    }
}
