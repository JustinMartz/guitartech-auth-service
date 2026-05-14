package tech.guitar.auth.dto;

import java.time.Instant;

public record UserJwtDto(Long id, String username, String token, Instant tokenExpiresAt) {}
