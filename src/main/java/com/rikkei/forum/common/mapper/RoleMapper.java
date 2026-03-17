package com.rikkei.forum.common.mapper;

import com.rikkei.forum.modules.user.dto.response.RoleResponse;
import com.rikkei.forum.modules.user.entity.Role;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {
    public RoleResponse toResponse(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getName(),
                role.getDescription()
        );
    }
}
