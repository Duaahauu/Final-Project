package com.rikkei.forum.modules.user.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
        @NotBlank(message = "{role.name_required}")
        String name,
        String description
) {
}
