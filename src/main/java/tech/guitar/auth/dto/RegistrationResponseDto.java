package tech.guitar.auth.dto;

import java.time.Instant;
import java.util.UUID;

public record RegistrationResponseDto(
    UUID id,
    String username,
    String token,
    Instant tokenExpiresAt
) {}
