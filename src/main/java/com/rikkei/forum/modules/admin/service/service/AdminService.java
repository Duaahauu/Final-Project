package com.rikkei.forum.modules.admin.service.service;

import com.rikkei.forum.modules.user.entity.User;

import java.util.List;

public interface AdminService {

    List<User> getAllUsers();

    User create(User user);
}
