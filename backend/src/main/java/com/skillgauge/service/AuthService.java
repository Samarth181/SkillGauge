package com.skillgauge.service;

import com.skillgauge.dto.Records.AuthRequest;
import com.skillgauge.dto.Records.AuthResponse;
import com.skillgauge.exception.ApiException;
import com.skillgauge.model.User;
import com.skillgauge.repository.UserRepository;
import com.skillgauge.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.users = users;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(AuthRequest req) {
        String username = req.username() == null ? "" : req.username().trim();
        String password = req.password() == null ? "" : req.password();

        if (!username.matches("[A-Za-z0-9_]{3,50}")) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Username must be 3-50 letters, numbers or underscores");
        }
        // BCrypt only reads the first 72 bytes, so we cap the length.
        if (password.length() < 6 || password.length() > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be 6-72 characters");
        }
        if (users.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already taken");
        }

        // New accounts are always USER. Nobody can register as ADMIN.
        users.save(new User(username, encoder.encode(password), "USER"));
        return new AuthResponse(jwtUtil.createToken(username, "USER"), username, "USER");
    }

    public AuthResponse login(AuthRequest req) {
        String username = req.username() == null ? "" : req.username().trim();
        String password = req.password() == null ? "" : req.password();

        // Same message for "no such user" and "wrong password", so attackers can't tell which.
        User user = users.findByUsername(username)
                .filter(u -> encoder.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"));

        return new AuthResponse(jwtUtil.createToken(user.getUsername(), user.getRole()),
                user.getUsername(), user.getRole());
    }
}
