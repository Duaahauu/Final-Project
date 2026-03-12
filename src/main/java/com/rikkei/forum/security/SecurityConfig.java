package com.rikkei.forum.security;

import com.rikkei.forum.config.CorsConfig;
import com.rikkei.forum.security.exception.CustomAccessDeniedHandler;
import com.rikkei.forum.security.exception.CustomAuthenticationEntryPoint;
import com.rikkei.forum.security.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Đây là lớp cấu hình bảo mật chung cho toàn hệ thống.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    // ─── Các endpoint PUBLIC (không cần token) ─────────────────────────────
    private static final String[] PUBLIC_URLS = {
            // Auth
            "/auth/register",
            "/auth/login",
            "/auth/logout",
            // Swagger / OpenAPI
            "/swagger-ui/**",
            "/v3/api-docs/**",

            //Admin Login//
            "/admin/login",

            // sub-forums
            "/sub-forums/",

            // posts
            "/posts/"

    };

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CorsConfig corsConfig;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfig.corsConfigurationSource()))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Phân quyền endpoint
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        .requestMatchers(HttpMethod.GET, "/users/{id}/profile").permitAll()

                        // Chỉ ADMIN
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // MODERATOR hoặc ADMIN
                        .requestMatchers("/moderator/**").hasAnyRole("MODERATOR", "ADMIN")

                        // Còn lại phải xác thực
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

                .build();
    }
}
