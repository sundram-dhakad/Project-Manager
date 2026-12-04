package com.devtrack.auth.service;

import com.devtrack.auth.model.AppUser;
import com.devtrack.auth.repository.UserRepository;
import com.devtrack.auth.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String register(String username, String password) {
        username = normalizeUsername(username);
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken");
        }
        String encodedPassword = passwordEncoder.encode(password);
        userRepository.save(username, encodedPassword);
        return jwtUtil.generateToken(username);
    }

    public String login(String username, String password) {
        username = username == null ? null : username.trim();
        if (username == null || username.isEmpty() || password == null) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        Optional<AppUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        AppUser user = userOpt.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        return jwtUtil.generateToken(username);
    }

    private String normalizeUsername(String username) {
        String normalized = username == null ? "" : username.trim();
        if (normalized.isEmpty() || normalized.length() > 50) {
            throw new IllegalArgumentException("Username must contain 1 to 50 characters");
        }
        return normalized;
    }
}
