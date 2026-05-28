package tech.guitar.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record UserJwtDto(
    Long id,
    String username,
    String token,
    @JsonProperty("token_expires_at") Instant tokenExpiresAt) {}
