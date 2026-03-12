package com.rikkei.forum.modules.auth.service.service;

import com.rikkei.forum.modules.user.entity.Role;

import java.util.List;

public interface RoleService {
    List<Role> getAllRoles();
    Role find(String name);
    Role create(String name);
    void deleteRole(String name);
    void assignRoleToUser(Long userId, String name);
    void revokeRoleFromUser(Long userId, String name);
}
