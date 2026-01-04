package tech.guitar.auth.dto;

import java.util.UUID;

public record LoginResponseDto(
    UUID id,
    String username,
    String email,
    String role,
    String token
) {}
