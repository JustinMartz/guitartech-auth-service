package tech.guitar.auth.dto;

import java.time.Instant;
import java.util.UUID;

public record UserJwtDto(UUID id, String username, String token, Instant tokenExpiresAt) {

}
