package tech.guitar.auth.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tech.guitar.auth.entity.EmailVerificationCodeEntity;

@DataJpaTest
@Testcontainers
@DisplayName("Verification repository")
public class VerificationRepositoryTest {
  private static final String CORRECT_EMAIL = "gary@google.com";
  private static final String INCORRECT_EMAIL = "dan@danco.com";
  private static final int EXPIRATION_MINUTES = 10;

  @Autowired private VerificationRepository verificationRepository;
  @Autowired private JdbcTemplate jdbcTemplate;

  @SuppressWarnings("resource")
  @Container
  @ServiceConnection
  public static PostgreSQLContainer<?> postgreSQLContainer =
      new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"))
          .withUsername("test")
          .withPassword("test")
          .withReuse(false)
          .withCommand("-c", "timezone=UTC");

  @Test
  @DisplayName("findByExpiresOnGreaterThanEqualAndUserEmailEquals() should return entities")
  void findByExpiresAtGreaterThanEqualAndUserEmailEqualReturnsEntities() {
    // Arrange
    Instant now = Instant.now();
    // 1. Unexpired with correct email
    jdbcTemplate.update(
        "INSERT INTO email_verification_code (code, user_email, is_invalid, expires_at) VALUES (?,"
            + " ?, ?, ?)",
        UUID.randomUUID().toString(),
        CORRECT_EMAIL,
        false,
        Timestamp.from(now));

    // 2. Expired with correct email
    jdbcTemplate.update(
        "INSERT INTO email_verification_code (code, user_email, is_invalid, expires_at) VALUES (?,"
            + " ?, ?, ?)",
        UUID.randomUUID().toString(),
        CORRECT_EMAIL,
        false,
        Timestamp.from(now.minus(Duration.ofMinutes(11))));

    // 3. Unexpired with incorrect email
    jdbcTemplate.update(
        "INSERT INTO email_verification_code (code, user_email, is_invalid, expires_at) VALUES (?,"
            + " ?, ?, ?)",
        UUID.randomUUID().toString(),
        INCORRECT_EMAIL,
        false,
        Timestamp.from(now));

    // 4. Expired with incorrect email
    jdbcTemplate.update(
        "INSERT INTO email_verification_code (code, user_email, is_invalid, expires_at) VALUES (?,"
            + " ?, ?, ?)",
        UUID.randomUUID().toString(),
        INCORRECT_EMAIL,
        false,
        Timestamp.from(now.minus(Duration.ofMinutes(11))));

    // Act
    List<EmailVerificationCodeEntity> foundCodeEntities =
        verificationRepository.findByExpiresAtGreaterThanEqualAndUserEmailEquals(
            now.minus(Duration.ofMinutes(EXPIRATION_MINUTES)), CORRECT_EMAIL);

    // Assert
    assertNotNull(foundCodeEntities);
    assertEquals(1, foundCodeEntities.size());
    assertEquals(CORRECT_EMAIL, foundCodeEntities.get(0).getUserEmail());
    assertTrue(foundCodeEntities.get(0).getExpiresAt().isAfter(now.minus(Duration.ofMinutes(10))));
  }

  @Test
  void findByCodeReturnsEntityOptional() {
    // Arrange
    List<EmailVerificationCodeEntity> entitiesToSave = new ArrayList<>();
    String validCode = UUID.randomUUID().toString();
    for (int i = 0; i < 10; i++) {
      EmailVerificationCodeEntity code =
          i < 9
              ? new EmailVerificationCodeEntity()
                  .setCode(UUID.randomUUID().toString())
                  .setUserEmail(INCORRECT_EMAIL)
              : new EmailVerificationCodeEntity().setCode(validCode).setUserEmail(CORRECT_EMAIL);
      entitiesToSave.add(code);
    }
    verificationRepository.saveAllAndFlush(entitiesToSave);

    // Act
    Optional<EmailVerificationCodeEntity> codeOptional =
        verificationRepository.findByCode(validCode);

    // Assert
    assertNotNull(codeOptional);
    assertTrue(codeOptional.isPresent());
    assertEquals(validCode, codeOptional.get().getCode());
  }
}
