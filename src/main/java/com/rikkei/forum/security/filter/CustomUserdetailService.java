package com.rikkei.forum.security.filter;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface CustomUserdetailService extends UserDetailsService {
    /**
     * Load UserDetails bằng userId (Long).
     *
     * @param id userId từ database
     * @return UserDetails tương ứng
     * @throws org.springframework.security.core.userdetails.UsernameNotFoundException nếu không tìm thấy
     */
    UserDetails loadUserById(Long id);
}
