package tech.guitar.auth.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordDto(
    @NotEmpty(message = "Password is required.") @Size(min = 8, max = 128, message = "Password must be at least {min} characters.") @Pattern(
            regexp = "^(?!.*\\s{2})(?=.*[A-Z])(?=.*[!@#$%^&*]).+$",
            message =
                "Password must contain at least one uppercase letter and one"
                    + " special character (!@#$%^&*), and cannot have consecutive"
                    + " spaces.")
        String password) {}
