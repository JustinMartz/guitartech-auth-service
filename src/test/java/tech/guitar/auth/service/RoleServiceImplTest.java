package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.entity.EntitlementEntity;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.exception.InvalidRoleException;
import tech.guitar.auth.exception.RoleNotFoundException;
import tech.guitar.auth.repository.RoleRepository;

@DisplayName("RoleServiceImpl")
@ExtendWith(MockitoExtension.class)
public class RoleServiceImplTest {
  private static final String PLAYER_ROLE_NAME = "PLAYER";
  private static final String PLAYER_ROLE_DESCRIPTION = "GuitarTech Player";
  private static final String ENTITLEMENT_NAME = "app.guitar.create";
  private static final String ENTITLEMENT_DESCRIPTION = "Create a guitar.";
  private static final String ADMIN_ROLE_NAME = "ADMIN";
  private static final String ADMIN_ROLE_DESCRIPTION = "GuitarTech Administrator";
  private static final String ROLE_CREATE_ENTITLEMENT_NAME = "auth-service.role.create";
  private static final String ROLE_CREATE_ENTITLEMENT_DESCRIPTION = "Create a role.";
  private static final String PLAYER_ROLE = "PLAYER";
  private static final String PLAYER_DESCRIPTION = "GuitarTech Player";
  private static final String INVALID_ROLE_EXCEPTION_MESSAGE = "Invalid role: ";
  private static final String NONEXISTENT_ROLE = "CHIEF";
  private static final String ROLE_NOT_FOUND_MESSAGE = "Role not found.";

  @Mock private RoleRepository mockRoleRepository;

  @InjectMocks private RoleServiceImpl roleService;

  @Test
  @DisplayName("getRoleByName() should return Role")
  void getRoleByName_shouldReturn_Role() {
    RoleEntity roleEntity = new RoleEntity(1L, PLAYER_ROLE, PLAYER_DESCRIPTION, null);

    when(mockRoleRepository.findByName(eq(PLAYER_ROLE))).thenReturn(Optional.of(roleEntity));

    // Act
    Role returnedRole = roleService.getRoleByName(PLAYER_ROLE);

    // Assert
    assertNotNull(returnedRole);
    assertEquals(roleEntity.getName(), returnedRole.getName());
    assertEquals(roleEntity.getDescription(), returnedRole.getDescription());
    assertTrue(returnedRole.getEntitlements() instanceof Set);

    verify(mockRoleRepository).findByName(eq(PLAYER_ROLE));
  }

  @Test
  @DisplayName("getRoleByName() should throw InvalidRoleException when role not found")
  void getRoleByName_shouldThrow_InvalidRoleException() {
    // Act
    InvalidRoleException thrown =
        assertThrows(InvalidRoleException.class, () -> roleService.getRoleByName(NONEXISTENT_ROLE));

    // Assert
    assertNotNull(thrown);
    assertEquals(INVALID_ROLE_EXCEPTION_MESSAGE + NONEXISTENT_ROLE, thrown.getMessage());
  }

  @Test
  @DisplayName("getAllRoles() should return Set<Role>")
  void getAllRoles_shouldReturn_RoleSet() {
    EntitlementEntity entitlementEntity =
        new EntitlementEntity(1L, ENTITLEMENT_NAME, ENTITLEMENT_DESCRIPTION);
    RoleEntity playerRoleEntity =
        new RoleEntity(1L, PLAYER_ROLE_NAME, PLAYER_ROLE_DESCRIPTION, Set.of(entitlementEntity));
    EntitlementEntity createRoleEntitlementEntity =
        new EntitlementEntity(
            2L, ROLE_CREATE_ENTITLEMENT_NAME, ROLE_CREATE_ENTITLEMENT_DESCRIPTION);
    RoleEntity adminRoleEntity =
        new RoleEntity(
            2L, ADMIN_ROLE_NAME, ADMIN_ROLE_DESCRIPTION, Set.of(createRoleEntitlementEntity));
    List<RoleEntity> roleEntities = List.of(playerRoleEntity, adminRoleEntity);

    when(mockRoleRepository.findAll()).thenReturn(roleEntities);

    // Act
    Set<Role> roles = roleService.getAllRoles();

    // Assert
    assertNotNull(roles);
    assertEquals(2, roles.size());
    assertTrue(roles.stream().anyMatch(r -> PLAYER_ROLE_NAME.equals(r.getName())));
    assertTrue(roles.stream().anyMatch(r -> PLAYER_ROLE_DESCRIPTION.equals(r.getDescription())));
    assertEquals(
        entitlementEntity.getName(),
        roles.stream()
            .filter(r -> PLAYER_ROLE_NAME.equals(r.getName()))
            .findFirst()
            .get()
            .getEntitlements()
            .stream()
            .filter(e -> ENTITLEMENT_NAME.equals(e.getName()))
            .findFirst()
            .get()
            .getName());
    assertEquals(
        entitlementEntity.getDescription(),
        roles.stream()
            .filter(r -> PLAYER_ROLE_NAME.equals(r.getName()))
            .findFirst()
            .get()
            .getEntitlements()
            .stream()
            .filter(e -> ENTITLEMENT_DESCRIPTION.equals(e.getDescription()))
            .findFirst()
            .get()
            .getDescription());
    assertNotNull(
        roles.stream()
            .filter(r -> PLAYER_ROLE_NAME.equals(r.getName()))
            .findFirst()
            .get()
            .getEntitlements()
            .stream()
            .findFirst()
            .get()
            .getId());
    assertFalse(
        roles.stream()
            .filter(r -> ADMIN_ROLE_NAME.equals(r.getName()))
            .findFirst()
            .get()
            .getEntitlements()
            .stream()
            .filter(e -> ROLE_CREATE_ENTITLEMENT_NAME.equals(e.getName()))
            .findFirst()
            .get()
            .equals(
                roles.stream()
                    .filter(r -> PLAYER_ROLE_NAME.equals(r.getName()))
                    .findFirst()
                    .get()
                    .getEntitlements()
                    .stream()
                    .filter(e -> ENTITLEMENT_NAME.equals(e.getName()))
                    .findFirst()
                    .get()));
    assertFalse(
        roles.stream()
            .filter(r -> PLAYER_ROLE_NAME.equals(r.getName()))
            .findFirst()
            .get()
            .equals(
                roles.stream().filter(r -> ADMIN_ROLE_NAME.equals(r.getName())).findFirst().get()));

    verify(mockRoleRepository).findAll();
  }

  @Test
  @DisplayName("createRole() should throw UnsupportedOperationException when not implemented")
  void createRole_shouldThrow_UnsupportedOperationException() {
    // Arrange
    Role mockRole = new Role(null, "NEWROLE", "New role description", null);

    // Act
    UnsupportedOperationException thrown =
        assertThrows(UnsupportedOperationException.class, () -> roleService.createRole(mockRole));

    // Assert
    assertNotNull(thrown);
    assertEquals("Unimplemented method 'createRole'", thrown.getMessage());
  }

  @Test
  @DisplayName("updateRole() should throw UnsupportedOperationException when not implemented")
  void updateRole_shouldThrow_UnsupportedOperationException() {
    // Arrange
    Role mockRole = new Role(null, "NEWROLE", "Updated role description", null);

    // Act
    UnsupportedOperationException thrown =
        assertThrows(UnsupportedOperationException.class, () -> roleService.updateRole(mockRole));

    // Assert
    assertNotNull(thrown);
    assertEquals("Unimplemented method 'updateRole'", thrown.getMessage());
  }

  @Test
  @DisplayName("deleteRole() should throw UnsupportedOperationException when not implemented")
  void deleteRole_shouldThrow_UnsupportedOperationException() {
    // Arrange
    Role mockRole = new Role(null, "NEWROLE", "Updated role description", null);

    // Act
    UnsupportedOperationException thrown =
        assertThrows(UnsupportedOperationException.class, () -> roleService.deleteRole(mockRole));

    // Assert
    assertNotNull(thrown);
    assertEquals("Unimplemented method 'deleteRole'", thrown.getMessage());
  }

  @Test
  @DisplayName("getRoleById() should return Role when give valid ID")
  void getRoleById_ShouldReturn_Role() {
    // Arrange
    EntitlementEntity entitlementEntity =
        new EntitlementEntity(1L, ENTITLEMENT_NAME, ENTITLEMENT_DESCRIPTION);
    RoleEntity playerRoleEntity =
        new RoleEntity(1L, PLAYER_ROLE_NAME, PLAYER_ROLE_DESCRIPTION, Set.of(entitlementEntity));

    when(mockRoleRepository.findById(eq(1L))).thenReturn(Optional.of(playerRoleEntity));

    // Act
    Role role = roleService.getRoleById(1L);

    // Assert
    assertNotNull(role);
    assertEquals(playerRoleEntity.getId(), role.getId());
    assertEquals(playerRoleEntity.getName(), role.getName());
    assertEquals(playerRoleEntity.getDescription(), role.getDescription());
    assertEquals(
        playerRoleEntity.getEntitlements().stream().findFirst().get().getId(),
        role.getEntitlements().stream().findFirst().get().getId());
    assertEquals(
        playerRoleEntity.getEntitlements().stream().findFirst().get().getName(),
        role.getEntitlements().stream().findFirst().get().getName());
    assertEquals(
        playerRoleEntity.getEntitlements().stream().findFirst().get().getDescription(),
        role.getEntitlements().stream().findFirst().get().getDescription());

    verify(mockRoleRepository).findById(eq(1L));
  }

  @Test
  @DisplayName("getRoleById() should throw RoleNotFoundException when RoleEntity not returned")
  void getRoleById_ShouldThrow_RoleNotFoundException() {
    // Arrange
    when(mockRoleRepository.findById(eq(1L))).thenReturn(Optional.empty());

    // Act
    RoleNotFoundException thrown =
        assertThrows(RoleNotFoundException.class, () -> roleService.getRoleById(1L));

    // Assert
    assertNotNull(thrown);
    assertEquals(ROLE_NOT_FOUND_MESSAGE, thrown.getMessage());

    verify(mockRoleRepository).findById(eq(1L));
  }
}
