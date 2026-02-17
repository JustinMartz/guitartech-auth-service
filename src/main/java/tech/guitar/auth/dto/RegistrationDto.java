package tech.guitar.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationDto(
    @NotBlank(message = "Username is required.")
        @Size(min = 3, max = 32, message = "Username must be between {min} and {max} characters.")
        @Pattern(
            regexp = "^[a-zA-Z0-9._-]+$",
            message =
                "Username can only contain letters, numbers, dots, underscores, and" + " hyphens.")
        String username,
    @NotEmpty(message = "Password is required.")
        @Size(min = 8, max = 128, message = "Password must be at least {min} characters.")
        @Pattern(
            regexp = "^(?!.*\\s{2})(?=.*[A-Z])(?=.*[!@#$%^&*]).+$",
            message =
                "Password must contain at least one uppercase letter and one"
                    + " special character (!@#$%^&*), and cannot have consecutive"
                    + " spaces.")
        String password,
    @JsonProperty(required = false) @Email(message = "Email address must be valid.") String email) {
  public RegistrationDto(String username, String email) {
    this(username, null, email);
  }
}
