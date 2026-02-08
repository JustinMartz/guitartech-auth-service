package tech.guitar.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;

public record UpdateUserDto(
    @JsonProperty(required = false) String username,
    @JsonProperty(required = false) @Email(message = "Email must be valid.") String email,
    @JsonProperty(required = false) String role) {}
