package com.rikkei.forum.security.service;

import com.rikkei.forum.modules.auth.entity.BlacklistedToken;
import com.rikkei.forum.modules.auth.repository.BlacklistedTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvalidTokenServiceImpl implements InvalidTokenService {

    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final JwtService jwtService;

    @Override
    public void invalidate(String token) {
        if (token == null || token.isBlank()) return;
        try {
            Date expiration = jwtService.extractExpiration(token);
            LocalDateTime expiresAt = expiration.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            if (expiresAt.isAfter(LocalDateTime.now())) {
                blacklistedTokenRepository.save(
                        BlacklistedToken.builder()
                                .token(token)
                                .expiresAt(expiresAt)
                                .build()
                );
                log.debug("[InvalidToken] Token bị vô hiệu hóa, hết hạn lúc: {}", expiresAt);
            }
            // Token đã hết hạn → không cần lưu
        } catch (Exception e) {
            log.warn("[InvalidToken] Không thể vô hiệu hóa token: {}", e.getMessage());
        }
    }

    @Override
    public boolean isInvalid(String token) {
        if (token == null || token.isBlank()) return false;
        return blacklistedTokenRepository.existsByToken(token);
    }
}
