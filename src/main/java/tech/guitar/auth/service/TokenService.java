package tech.guitar.auth.service;

import io.jsonwebtoken.Claims;
import java.time.Instant;
import tech.guitar.auth.domain.User;

public interface TokenService {
  String generateToken(User user);

  Instant getTokenExpirationInstant();

  Claims parseToken(String token);
}
