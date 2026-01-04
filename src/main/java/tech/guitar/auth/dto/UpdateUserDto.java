package tech.guitar.auth.dto;

import jakarta.validation.constraints.Email;

public record UpdateUserDto(
    String username,

    @Email(message = "Email must be valid.")
    String email,

    String role
) {}
