package com.example.demo.controller;
import com.example.demo.dto.AuthResponse;
import com.example.demo.model.User;
import com.example.demo.security.GoogleTokenVerifier;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.UserService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService         userService;
    private final JwtUtil             jwtUtil;
    private final GoogleTokenVerifier googleTokenVerifier;

    // ── Register ──────────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.register(user));
    }

    // ── Email / Password Login ────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(userService.login(req.getEmail(), req.getPassword()));
    }

    // ── Google OAuth ──────────────────────────────────────────────
    // Frontend sends the raw Google ID token (credential).
    // We verify it server-side with Google's public keys — only then trust the email.
    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleAuth(@RequestBody GoogleAuthRequest req) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(req.getCredential());
        String email = payload.getEmail();
        String name  = (String) payload.get("name");
        return ResponseEntity.ok(userService.loginOrRegisterWithGoogle(email, name, req.getRole()));
    }

    // ── Refresh Token ─────────────────────────────────────────────
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing refresh token"));
        }
        try {
            Claims claims = jwtUtil.validateAndGetClaims(refreshToken);
            if (!jwtUtil.isRefreshToken(claims)) {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid token type"));
            }
            return ResponseEntity.ok(userService.refreshTokens(jwtUtil.getUserId(claims)));
        } catch (JwtException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Refresh token expired. Please log in again."));
        }
    }

    // ── Request DTOs ──────────────────────────────────────────────
    public static class LoginRequest {
        private String email;
        private String password;
        public String getEmail()              { return email; }
        public void   setEmail(String e)      { this.email = e; }
        public String getPassword()           { return password; }
        public void   setPassword(String p)   { this.password = p; }
    }

    public static class GoogleAuthRequest {
        private String credential; // raw Google ID token — verified server-side
        private String role;       // "JOBSEEKER" or "EMPLOYER"
        public String getCredential()         { return credential; }
        public void   setCredential(String c) { this.credential = c; }
        public String getRole()               { return role; }
        public void   setRole(String r)       { this.role = r; }
    }
}