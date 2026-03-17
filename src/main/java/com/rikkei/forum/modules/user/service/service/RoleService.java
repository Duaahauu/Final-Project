package com.rikkei.forum.modules.user.service.service;

import com.rikkei.forum.modules.user.dto.request.RoleRequest;
import com.rikkei.forum.modules.user.dto.request.RoleUpdateRequest;
import com.rikkei.forum.modules.user.dto.response.RoleResponse;
import com.rikkei.forum.modules.user.entity.Role;

import java.util.List;

public interface RoleService {
    List<RoleResponse> getAllRoles();
    RoleResponse find(String name);
    RoleResponse create(RoleRequest request);
    RoleResponse update(String name, RoleUpdateRequest request);
    void deleteRole(String name);
    void assignRoleToUser(Long userId, String name);
    void revokeRoleFromUser(Long userId, String name);

    // helper
    Role findRole(String name);
}
