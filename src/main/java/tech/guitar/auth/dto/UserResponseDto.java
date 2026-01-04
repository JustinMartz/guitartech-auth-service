package tech.guitar.auth.dto;

import java.util.UUID;

public record UserResponseDto(
    UUID id,
    String username,
    String email,
    String role
) {}
