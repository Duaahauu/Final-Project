package com.rikkei.forum.modules.auth.service.service;

import com.rikkei.forum.modules.user.entity.Role;

import java.util.List;

public interface RoleService {

    List<Role> getAllRoles();
    Role findOrCreate(String name);
    Role findById(Long id);
    void deleteRole(Long id);
    void assignRoleToUser(Long userId, Long roleId);
    void revokeRoleFromUser(Long userId, Long roleId);

    //set up admin
    void createAdmin();
}
