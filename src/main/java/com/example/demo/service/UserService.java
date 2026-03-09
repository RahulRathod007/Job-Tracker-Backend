package com.example.demo.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;

@Service
public class UserService {

    private final UserRepository  userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil         jwtUtil;

    public UserService(UserRepository userRepo, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepo        = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil         = jwtUtil;
    }

    // ── Register (email/password) ─────────────────────────────────
    public AuthResponse register(User user) {
        if (userRepo.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setOauthProvider("local");
        return buildAuthResponse(userRepo.save(user));
    }

    // ── Login (email/password) ────────────────────────────────────
    public AuthResponse login(String email, String password) {
        User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if ("google".equals(user.getOauthProvider())) {
            throw new IllegalArgumentException("This account uses Google sign-in. Please use 'Continue with Google'.");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        return buildAuthResponse(user);
    }

    // ── Google OAuth login / auto-register ───────────────────────
    public AuthResponse loginOrRegisterWithGoogle(String email, String name, String role) {
        User user = userRepo.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setEmail(email);
            u.setName(name);
            u.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            u.setOauthProvider("google");
            u.setRole(role != null && !role.isBlank() ? role.toUpperCase() : "JOBSEEKER");
            return userRepo.save(u);
        });
        return buildAuthResponse(user);
    }

    // ── Refresh tokens ────────────────────────────────────────────
    public AuthResponse refreshTokens(Integer userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found."));
        return buildAuthResponse(user);
    }

    // ── Helpers ───────────────────────────────────────────────────
    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse(
            jwtUtil.generateAccessToken(user.getUserId(), user.getEmail(), user.getRole()),
            jwtUtil.generateRefreshToken(user.getUserId()),
            user.getUserId(), user.getName(), user.getEmail(),
            user.getRole(), user.getProfilePicture(), user.getCvFilename()
        );
    }

    public List<User> getAllUsers() { return userRepo.findAll(); }
}