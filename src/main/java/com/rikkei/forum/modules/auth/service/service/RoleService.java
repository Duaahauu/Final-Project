package com.rikkei.forum.modules.auth.service.service;

import com.rikkei.forum.modules.user.entity.Role;

public interface RoleService {

    Role findOrCreate(String name);
    Role findById(Long id);
    void deleteRole(Long id);
}
