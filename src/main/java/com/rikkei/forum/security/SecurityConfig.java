package com.rikkei.forum.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Đây là lớp cấu hình bảo mật chung cho toàn hệ thống.
 * */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity               // Cho phép @PreAuthorize trên các method
@RequiredArgsConstructor
public class SecurityConfig {

    // ─── Các endpoint PUBLIC (không cần token) ─────────────────────────────
    private static final String[] PUBLIC_URLS = {
            // Auth
            "/auth/register",
            "/auth/login",
            "/auth/verify-email",
            "/auth/forgot-password",
            "/auth/reset-password",
            "/auth/refresh-token",

            // WebSocket handshake
            "/ws/**",

            // Swagger / API Docs (dev only; disable trong prod)
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/actuator/health"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
