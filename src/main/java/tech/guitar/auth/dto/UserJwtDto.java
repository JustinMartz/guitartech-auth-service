package tech.guitar.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record UserJwtDto(
    UUID id,
    String username,
    String token,
    @JsonProperty("token_expires_at") Instant tokenExpiresAt) {}
