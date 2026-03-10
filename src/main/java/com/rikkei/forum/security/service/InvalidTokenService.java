package com.rikkei.forum.security.service;

public interface InvalidTokenService {

    /**
     * Thêm token vào blacklist.
     * TTL trong Redis = thời gian còn lại của token để tự động dọn dẹp.
     */
    void invalidate(String token);

    /**
     * Kiểm tra token có bị vô hiệu hóa không.
     */
    boolean isInvalid(String token);
}