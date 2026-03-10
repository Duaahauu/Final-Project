package com.rikkei.forum.security.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvalidTokenServiceImpl implements InvalidTokenService {

    private static final String BLACKLIST_PREFIX = "blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final JwtService jwtService;

    @Override
    public void invalidate(String token) {
        if (token == null || token.isBlank()) return;
        try {
            Date expiration = jwtService.extractExpiration(token);
            long ttlMillis = expiration.getTime() - System.currentTimeMillis();
            if (ttlMillis > 0) {
                redisTemplate.opsForValue().set(
                        BLACKLIST_PREFIX + token,
                        "1",
                        Duration.ofMillis(ttlMillis)
                );
                log.debug("[InvalidToken] Token bị vô hiệu hóa, TTL={}ms", ttlMillis);
            }
            // ttlMillis <= 0 nghĩa là token đã hết hạn → không cần blacklist
        } catch (Exception e) {
            log.warn("[InvalidToken] Không thể vô hiệu hóa token: {}", e.getMessage());
        }
    }

    @Override
    public boolean isInvalid(String token) {
        if (token == null || token.isBlank()) return false;
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + token));
        } catch (Exception e) {
            log.warn("[InvalidToken] Không thể kết nối Redis, bỏ qua kiểm tra blacklist: {}", e.getMessage());
            return false;
        }
    }
}