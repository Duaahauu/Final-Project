package com.rikkei.forum.config.properties;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Component
public class EndpointProperties {
    private final List<String> publicEndpoints = List.of(
            "/auth/**",
            "/admin/login",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/sub-forums",
            "/sub-forums/**",
            "/posts",
            "/posts/**",
            "/categories",
            "/categories/**"
    );
}
