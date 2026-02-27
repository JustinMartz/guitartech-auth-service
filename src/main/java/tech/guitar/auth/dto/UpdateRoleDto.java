package tech.guitar.auth.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

public record UpdateRoleDto(
    @NotEmpty(message = "'role' property cannot be empty.")
        @Pattern(regexp = "/^PLAYER$|^ADMIN$/gm", message = "Please provide a valid role.")
        String role) {}
