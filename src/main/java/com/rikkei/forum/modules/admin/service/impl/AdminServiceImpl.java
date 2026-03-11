package com.rikkei.forum.modules.admin.service.impl;

import com.rikkei.forum.modules.admin.repository.AdminRepository;
import com.rikkei.forum.modules.admin.service.service.AdminService;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User create(User user) {
        return adminRepository.save(user);
    }
}
