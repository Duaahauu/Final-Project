package com.rikkei.forum.modules.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class RegisterRequest {

    @NotBlank(message = "{auth.username.required}")
    private String username;

    @NotBlank(message = "{auth.email.required}")
    @Email(message = "{auth.email.invalid}")
    private String email;

    @NotBlank(message = "{auth.password.required}")
    private String password;

    @NotBlank(message = "{auth.confirm_password.required}")
    private String confirmPassword;

    private String lastName;

    private String firstName;
}
