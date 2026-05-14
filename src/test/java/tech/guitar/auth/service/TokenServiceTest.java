package tech.guitar.auth.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.jsonwebtoken.Claims;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.mapper.UserMapper;

@DisplayName("TokenService")
public class TokenServiceTest extends AbstractIntegrationTest {

  @Autowired private TokenService jwtTokenService;

  private static final String CLAIM_KEY_ROLE = "role";
  private static final String CLAIM_VALUE_PLAYER = Role.PLAYER.getValue();
  private static final String CLAIM_KEY_ISPAIDUSER = "isPaidUser";
  private static final boolean CLAIM_VALUE_FALSE = false;
  private static final String CLAIM_KEY_SUB = "sub";
  private static final String CLAIM_KEY_ISSUED_AT = "iat";
  private static final String CLAIM_KEY_EXPIRES_AT = "exp";

  @Test
  @DisplayName("should generate valid token for user")
  void shouldGenerateValidToken() {
    // Arrange
    UserEntity userEntity =
        new UserEntity()
            .setId(1L)
            .setExternalId(UUID.randomUUID())
            .setUsername("gary")
            .setEmail("gary@google.com")
            .setRole(Role.PLAYER)
            .setRegistered(true);
    User user = UserMapper.toDomain(userEntity);

    // Act
    String token = jwtTokenService.generateToken(user);
    Claims claims = jwtTokenService.parseToken(token);
    Instant expirationInstant = jwtTokenService.getTokenExpirationInstant();

    // Assert
    assertThat(token).isNotNull();
    assertThat(claims.get(CLAIM_KEY_ROLE)).isEqualTo(CLAIM_VALUE_PLAYER);
    assertThat(claims.get(CLAIM_KEY_ISPAIDUSER)).isEqualTo(CLAIM_VALUE_FALSE);
    assertThat(claims.get(CLAIM_KEY_SUB)).isEqualTo(user.getId().toString());
    assertThat(Instant.ofEpochSecond((Integer) claims.get(CLAIM_KEY_ISSUED_AT)))
        .isBefore(Instant.now());
    assertThat(Instant.ofEpochSecond((Integer) claims.get(CLAIM_KEY_EXPIRES_AT)))
        .isAfter(Instant.now());
    assertThat(expirationInstant).isAfter(Instant.now());

    // TODO: Add verify() to all tests
  }
}
