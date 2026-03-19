package com.rikkei.forum.modules.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserProfileUpdateRequest(
        @NotBlank(message = "{auth.username.required}")
        String username,
        @NotBlank(message = "{auth.email.required}")
        @Email(message = "{auth.email.invalid}")
        String email,
        @NotBlank(message = "{user.full_name_required}")
        String fullName,
        String avatarUrl,
        String bio
) {
}
