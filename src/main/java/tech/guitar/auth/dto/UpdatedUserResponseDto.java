package tech.guitar.auth.dto;

import java.util.UUID;

public record UpdatedUserResponseDto(
    UUID id,
    String username,
    String email,
    String role
) {}
