package com.skillgauge.config;

import com.skillgauge.model.User;
import com.skillgauge.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Runs once at startup. Creates the admin account if it doesn't exist yet.
// We do this in Java (not SQL) because the password must be BCrypt-hashed.
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminUsername;
    private final String adminPassword;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${admin.username}") String adminUsername,
                       @Value("${admin.password}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByUsername(adminUsername)) {
            users.save(new User(adminUsername, encoder.encode(adminPassword), "ADMIN"));
            System.out.println("Admin account created: " + adminUsername);
        }
    }
}
