package tech.guitar.auth.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
import tech.guitar.auth.entity.RoleEntity;

@DataJpaTest
@Testcontainers
@DisplayName("RoleRepository")
public class RoleRepositoryTest {
  private static final String PLAYER_ROLE_NAME = "PLAYER";
  private static final String PLAYER_ROLE_DESCRIPTION = "GuitarTech Player";
  private static final String ENTITLEMENT_NAME = "app.guitar.create";
  private static final String ENTITLEMENT_DESCRIPTION = "Create a guitar.";
  private static final String ADMIN_ROLE_NAME = "ADMIN";
  private static final String ADMIN_ROLE_DESCRIPTION = "GuitarTech Administrator";
  private static final String ROLE_CREATE_ENTITLEMENT_NAME = "auth-service.role.create";
  private static final String ROLE_CREATE_ENTITLEMENT_DESCRIPTION = "Create a role.";

  @Autowired private RoleRepository roleRepository;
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

    RoleEntity playerRoleEntity =
        new RoleEntity(null, PLAYER_ROLE_NAME, PLAYER_ROLE_DESCRIPTION, Set.of(entitlementEntity));
    roleRepository.save(playerRoleEntity);

    EntitlementEntity createRoleEntitlementEntity =
        new EntitlementEntity(
            null, ROLE_CREATE_ENTITLEMENT_NAME, ROLE_CREATE_ENTITLEMENT_DESCRIPTION);
    entitlementRepository.save(createRoleEntitlementEntity);

    RoleEntity adminRoleEntity =
        new RoleEntity(
            null, ADMIN_ROLE_NAME, ADMIN_ROLE_DESCRIPTION, Set.of(createRoleEntitlementEntity));
    roleRepository.save(adminRoleEntity);
  }

  @Test
  @DisplayName("findByName() should return RoleEntity when it exists")
  void findByName_shouldReturn_RoleEntity() {
    // Act
    Optional<RoleEntity> roleEntityOptional = roleRepository.findByName(PLAYER_ROLE_NAME);

    // Assert
    assertEquals(true, roleEntityOptional.isPresent());
    assertEquals(PLAYER_ROLE_NAME, roleEntityOptional.get().getName());
    assertEquals(PLAYER_ROLE_DESCRIPTION, roleEntityOptional.get().getDescription());
    assertTrue(roleEntityOptional.get().getEntitlements().size() > 0);
    assertTrue(roleEntityOptional.get().getCreatedAt().isBefore(Instant.now()));
    assertNotNull(roleEntityOptional.get().getId());
  }

  @Test
  @DisplayName("save() should throw when trying to save duplicate RoleEntity")
  void save_shouldThrow_Exception() {
    // Arrange
    EntitlementEntity entitlementEntity =
        new EntitlementEntity(1L, ENTITLEMENT_NAME, ENTITLEMENT_DESCRIPTION);
    RoleEntity roleEntity =
        new RoleEntity(null, PLAYER_ROLE_NAME, PLAYER_ROLE_DESCRIPTION, Set.of(entitlementEntity));

    // Act
    DataAccessException thrown =
        assertThrows(DataAccessException.class, () -> roleRepository.save(roleEntity));

    // Assert
    assertNotNull(thrown);
  }

  @Test
  @DisplayName("findAll() should return all RoleEntity records")
  void findAll_ShouldReturn_RoleEntities() {

    // Act
    List<RoleEntity> roleEntities = roleRepository.findAll();

    // Assert
    assertNotNull(roleEntities);
    assertEquals(2, roleEntities.size());
    assertFalse(roleEntities.getFirst().equals(roleEntities.getLast()));
    assertTrue(roleEntities.getFirst().getId() > 0);
    assertTrue(roleEntities.getFirst().getCreatedAt().isBefore(Instant.now()));
    assertEquals(PLAYER_ROLE_NAME, roleEntities.getFirst().getName());
    assertEquals(PLAYER_ROLE_DESCRIPTION, roleEntities.getFirst().getDescription());
    assertTrue(
        roleEntities.getFirst().getEntitlements().stream()
            .anyMatch(e -> ENTITLEMENT_NAME.equals(e.getName())));
    assertTrue(
        roleEntities.getFirst().getEntitlements().stream()
            .anyMatch(e -> ENTITLEMENT_DESCRIPTION.equals(e.getDescription())));
  }
}
