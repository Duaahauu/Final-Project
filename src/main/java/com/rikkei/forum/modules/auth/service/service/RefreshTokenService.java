package com.rikkei.forum.modules.auth.service.service;

import com.rikkei.forum.modules.user.entity.User;

public interface RefreshTokenService {

    void save(User user, String rawToken, String ipAddress, String deviceInfo);

    User validateAndGetUser(String rawToken);

    void revoke(String rawToken);

    void revokeAllByUser(Long userId);

    boolean isExpiredOrRevoked (Long Id);

}