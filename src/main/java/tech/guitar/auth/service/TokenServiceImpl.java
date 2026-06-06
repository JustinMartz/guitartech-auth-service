package tech.guitar.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.domain.User;

@Service
public class TokenServiceImpl implements TokenService {

  @Value("${jwt.secret}")
  private String jwtSecret;

  @Value("${jwt.expiration-ms}")
  private long jwtExpirationMs;

  private SecretKey key;

  @PostConstruct
  public void init() {
    this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
  }

  @Override
  public String generateToken(User user) {
    Set<Role> assignedRoles = user.getAssignedRoles();

    List<String> roles = assignedRoles.stream().map(Role::getName).toList();

    List<String> entitlements =
        assignedRoles.stream()
            .flatMap(role -> role.getEntitlements().stream())
            .map(entitlement -> entitlement.getName())
            .distinct()
            .toList();

    return Jwts.builder()
        .setSubject(user.getExternalId().toString())
        .claim("roles", roles)
        .claim("entitlements", entitlements)
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
        .signWith(key, SignatureAlgorithm.HS512)
        .compact();
  }

  @Override
  public Instant getTokenExpirationInstant() {
    return Instant.ofEpochMilli(System.currentTimeMillis() + jwtExpirationMs);
  }

  @Override
  public Claims parseToken(String token) {
    return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
  }
}
