package com.rikkei.forum.config.properties;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EndpointProperties {
    private final List<String> publicEndpoints = List.of(
            "/auth/**",
            "/admin/login",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/sub-forums/**",
            "/posts/**"
    );

    public List<String> getPublicEndpoints() {
        return publicEndpoints;
    }
}
