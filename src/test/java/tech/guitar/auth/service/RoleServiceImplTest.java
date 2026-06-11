package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.exception.InvalidRoleException;
import tech.guitar.auth.repository.RoleRepository;

@DisplayName("RoleServiceImpl")
@ExtendWith(MockitoExtension.class)
public class RoleServiceImplTest {
  private static final String PLAYER_ROLE = "PLAYER";
  private static final String PLAYER_DESCRIPTION = "GuitarTech Player";
  private static final String INVALID_ROLE_EXCEPTION_MESSAGE = "Invalid role: ";
  private static final String NONEXISTENT_ROLE = "CHIEF";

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
    assertEquals(PLAYER_ROLE, returnedRole.getName());
    assertEquals(PLAYER_DESCRIPTION, returnedRole.getDescription());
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
  @DisplayName("getAllRoles() should throw UnsupportedOperationException when not implemented")
  void getAllRoles_shouldThrow_UnsupportedOperationException() {
    // Act
    UnsupportedOperationException thrown =
        assertThrows(UnsupportedOperationException.class, () -> roleService.getAllRoles());

    // Assert
    assertNotNull(thrown);
    assertEquals("Unimplemented method 'getAllRoles'", thrown.getMessage());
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
}
