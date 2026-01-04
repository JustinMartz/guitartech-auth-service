package tech.guitar.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDto(
    @NotBlank(message = "Username or email is required.")
    String usernameOrEmail,

    @NotBlank(message = "Password is required.")
    String password
) {}
