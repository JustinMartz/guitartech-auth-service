package tech.guitar.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUsernameDto(
    @NotBlank(message = "Username is required.") @Size(min = 3, max = 32, message = "Username must be between {min} and {max} characters.") @Pattern(
            regexp = "^[a-zA-Z0-9._-]+$",
            message =
                "Username can only contain letters, numbers, dots, underscores, and" + " hyphens.")
        String username) {}
