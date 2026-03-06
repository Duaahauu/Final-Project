package com.rikkei.forum.security.service;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.List;

/**
 * Xử lý toàn bộ logic liên quan đến JWT: <p>
 *     - Ký token bằng HMAC-SHA256 (sign key) <br />
 *     - Tạo access token và refresh token <br />
 *     - Extract claims (subject, roles, expiration…) <br />
 *     - Verify tính hợp lệ của token.
 * </p>
 *
 * <p>
 * Sử dụng JJWT v0.12.6
 */
public interface JwtService {
    // =========================================================================
    // GENERATE TOKEN
    // =========================================================================
    /**
     * Tạo Access Token.
     * Payload gồm: sub (username), roles, type=access, iat, exp, iss
     */
    String generateAccessToken(UserDetails userDetails);
    /**
     * Tạo Refresh Token.
     * Payload tối giản: chỉ có sub, type=refresh, iat, exp, iss
     */
    String generateRefreshToken(UserDetails userDetails);
    // =========================================================================
    // EXTRACT — lấy thông tin từ token
    // =========================================================================
    Long extractUserId(String token);
    Date extractExpiration(String token);
    List<String> extractRoles(String token);
    boolean isRefreshToken(String token);
    boolean isAccessToken(String token);
    // =========================================================================
    // VERIFY — kiểm tra tính hợp lệ
    // =========================================================================
    boolean verifyToken(String token, Long userId);
    boolean verifySignature(String token);
}
