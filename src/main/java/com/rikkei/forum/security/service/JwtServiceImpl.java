package com.rikkei.forum.security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Slf4j
@Service
public class JwtServiceImpl implements JwtService {

    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;       // milliseconds
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;      // milliseconds
    @Value("${jwt.issuer}")
    private String issuer;

    private SecretKey signingKey;

    @PostConstruct
    private void initSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("JWT signing key initialized (algorithm: {})", signingKey.getAlgorithm());
    }

    @Override
    public String generateAccessToken(UserDetails userDetails) {
        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return buildToken(
                userDetails.getUsername(),
                Map.of("roles", roles, "type", "access"),
                accessTokenExpiration
        );
    }

    @Override
    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(
                userDetails.getUsername(),
                Map.of("type", "refresh"),
                refreshTokenExpiration
        );
    }

    @Override
    public Long extractUserId(String token) {
        String subject = extractClaim(token, Claims::getSubject);
        return Long.parseLong(subject);
    }

    @Override
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return extractClaim(token, claims -> claims.get("roles", List.class));
    }

    @Override
    public boolean isRefreshToken(String token) {
        String type = extractClaim(token, claims -> claims.get("type", String.class));
        return "refresh".equals(type);
    }

    @Override
    public boolean isAccessToken(String token) {
        String type = extractClaim(token, claims -> claims.get("type", String.class));
        return "access".equals(type);
    }

    @Override
    public boolean verifyToken(String token, Long userId) {
        try {
            Long tokenUserId = extractUserId(token);
            return tokenUserId.equals(userId) && !isTokenExpired(token);
        } catch (ExpiredJwtException ex) {
            log.warn("[JWT] Token hết hạn — userId: {}", ex.getClaims().getSubject());
            return false;
        } catch (JwtException ex) {
            log.warn("[JWT] Token không hợp lệ: {}", ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean verifySignature(String token) {
        try {
            extractAllClaims(token);  // throws nếu sai chữ ký hoặc hết hạn
            return true;
        } catch (ExpiredJwtException ex) {
            log.warn("[JWT] Token hết hạn: {}", ex.getMessage());
        } catch (JwtException ex) {
            log.warn("[JWT] Token không hợp lệ: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.warn("[JWT] Token rỗng hoặc null: {}", ex.getMessage());
        }
        return false;
    }

    // =========================================================================
    // PRIVATE HELPERS
    // =========================================================================

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private String buildToken(String subject, Map<String, Object> extraClaims, long expiration) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(subject)
                .issuer(issuer)
                .claims(extraClaims)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    /**
     * Parse và trả về tất cả claims.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
