package tech.guitar.auth.repository;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataAccessException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tech.guitar.auth.entity.EntitlementEntity;

@DataJpaTest
@Testcontainers
@DisplayName("EntitlementRepository")
public class EntitlementRepositoryTest {
  private static final String ENTITLEMENT_NAME = "app.guitar.create";
  private static final String ENTITLEMENT_DESCRIPTION = "Create a guitar.";

  @Autowired private EntitlementRepository entitlementRepository;

  @SuppressWarnings("resource")
  @Container
  @ServiceConnection
  public static PostgreSQLContainer<?> postgreSQLContainer =
      new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"))
          .withUsername("test")
          .withPassword("test")
          .withReuse(false)
          .withCommand("-c", "timezone=UTC");

  @BeforeEach
  void setup() {
    EntitlementEntity entitlementEntity =
        new EntitlementEntity(null, ENTITLEMENT_NAME, ENTITLEMENT_DESCRIPTION);
    entitlementRepository.save(entitlementEntity);
  }

  @Test
  @DisplayName("save() should throw when trying to save duplicate EntitlementEntity")
  void save_shouldThrow_Exception() {
    // Arrange
    EntitlementEntity entitlementEntity =
        new EntitlementEntity(null, ENTITLEMENT_NAME, ENTITLEMENT_DESCRIPTION);

    // Act
    DataAccessException thrown =
        assertThrows(
            DataAccessException.class, () -> entitlementRepository.save(entitlementEntity));

    // Assert
    assertNotNull(thrown);
  }
}
