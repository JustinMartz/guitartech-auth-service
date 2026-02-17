package tech.guitar.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

public record UpdateUserDto(
    @JsonProperty(required = false) String username,
    @JsonProperty(required = false) @Email(message = "Email must be valid.") String email,
    @JsonProperty(required = false) @Pattern(regexp = "^(PLAYER|ADMIN)$", message = "Invalid role.") String role) {}
