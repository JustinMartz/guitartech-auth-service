package tech.guitar.auth.service;

import io.jsonwebtoken.Claims;
import tech.guitar.auth.domain.User;

import java.time.Instant;

public interface TokenService {
    String generateToken(User user);

    Instant getTokenExpirationInstant();

    Claims parseToken(String token);
}
