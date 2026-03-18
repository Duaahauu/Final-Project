package com.rikkei.forum.security.filter;

import com.rikkei.forum.config.properties.EndpointProperties;
import com.rikkei.forum.security.service.InvalidTokenService;
import com.rikkei.forum.security.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final InvalidTokenService invalidTokenService;

    private final EndpointProperties endpointProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String token = extractCookie(request);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!jwtService.verifySignature(token)) {
            writeJWTFilterErrorResponses(response);
            return;
        }

        if (invalidTokenService.isInvalid(token)) {
            log.warn("[JWT Filter] Token đã bị vô hiệu hóa | path: {}", request.getRequestURI());
            writeJWTFilterErrorResponses(response);
            return;
        }

        if (!jwtService.isAccessToken(token)) {
            log.warn("[JWT Filter] Refresh token bị dùng để gọi API | path: {}",
                    request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        Long userId = jwtService.extractUserId(token);
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null && jwtService.verifyToken(token, userId)) {
            List<String> roles = jwtService.extractRoles(token);

            List<GrantedAuthority> authorities =
                    roles.stream()
                            .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role))
                            .toList();

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            authorities
                    );

            SecurityContextHolder.getContext().setAuthentication(authToken);
            log.debug("[JWT Filter] Xác thực userId={} | path: {}",
                    userId, request.getRequestURI());
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        if (path.startsWith("/auth/me")) {
            return false;
        }

        return endpointProperties
                .getPublicEndpoints()
                .stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    // Helper methods

    private String extractCookie(HttpServletRequest request) {
        String header = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length()).trim();
        }
        if (request.getCookies() != null) {
            for (jakarta.servlet.http.Cookie cookie : request.getCookies()) {
                if ("accessToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    private void writeJWTFilterErrorResponses(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write("""
                {
                  "code": "ACCESS_TOKEN_EXPIRED",
                  "message": "Phiên đăng nhập hết hạn"
                }
                """);
    }

}


