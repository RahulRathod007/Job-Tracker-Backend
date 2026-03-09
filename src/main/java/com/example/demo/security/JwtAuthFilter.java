package com.example.demo.security;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtAuthFilter(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        String authHeader = req.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtUtil.validateAndGetClaims(token);

            if (!jwtUtil.isAccessToken(claims)) {
                send401(res, "Invalid token type");
                return;
            }

            // Store claims as request attributes (for controllers to read)
            req.setAttribute("userId", jwtUtil.getUserId(claims));
            req.setAttribute("email",  jwtUtil.getEmail(claims));
            req.setAttribute("role",   jwtUtil.getRole(claims));

            // ✅ THIS WAS MISSING — tell Spring Security the user is authenticated
            String role = jwtUtil.getRole(claims);
            String principal = String.valueOf(jwtUtil.getUserId(claims));

            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    role != null
                        ? List.of(new SimpleGrantedAuthority("ROLE_" + role))
                        : List.of()
                );

            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (JwtException ex) {
            send401(res, "Token expired or invalid");
            return;
        }

        chain.doFilter(req, res);
    }

    private void send401(HttpServletResponse res, String msg) throws IOException {
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setContentType("application/json");
        res.getWriter().write(objectMapper.writeValueAsString(Map.of("error", msg)));
    }
}