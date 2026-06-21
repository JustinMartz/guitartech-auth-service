package tech.guitar.auth.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import tech.guitar.auth.domain.Entitlement;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.mapper.RoleModelAssembler;
import tech.guitar.auth.service.RoleService;

@DisplayName("RoleFacade")
@ExtendWith(MockitoExtension.class)
public class RoleFacadeTest {
  private static final Entitlement ENTITLEMENT_1 =
      new Entitlement(1L, UUID.randomUUID().toString(), UUID.randomUUID().toString());
  private static final Entitlement ENTITLEMENT_2 =
      new Entitlement(2L, UUID.randomUUID().toString(), UUID.randomUUID().toString());
  private static final Role ROLE_1 =
      new Role(
          1L, UUID.randomUUID().toString(), UUID.randomUUID().toString(), Set.of(ENTITLEMENT_1));
  private static final Role ROLE_2 =
      new Role(
          2L,
          UUID.randomUUID().toString(),
          UUID.randomUUID().toString(),
          Set.of(ENTITLEMENT_1, ENTITLEMENT_2));

  @Mock private RoleService mockRoleService;
  @Mock private RoleModelAssembler mockRoleModelAssembler;

  @InjectMocks private RoleFacade roleFacade;

  @Test
  @DisplayName("getAllRoles() should return HAL collection of Role objects")
  void getAllRoles_ShouldReturn_CollectionModelEntityModelRole() {
    // Arrange
    Set<Role> roles = Set.of(ROLE_1, ROLE_2);

    when(mockRoleService.getAllRoles()).thenReturn(roles);
    when(mockRoleModelAssembler.toModel(ROLE_1)).thenReturn(EntityModel.of(ROLE_1));
    when(mockRoleModelAssembler.toModel(ROLE_2)).thenReturn(EntityModel.of(ROLE_2));

    // Act
    CollectionModel<EntityModel<Role>> returnedRoles = roleFacade.getAllRoles();

    // Assert
    assertNotNull(returnedRoles);
    assertTrue(returnedRoles.hasLinks());
    assertEquals("/roles", returnedRoles.getRequiredLink("self").getHref());
    assertTrue(
        returnedRoles.getContent().stream()
            .anyMatch(
                model ->
                    model.getContent() != null
                        && ROLE_1.getName().equals(model.getContent().getName())));
    assertTrue(
        returnedRoles.getContent().stream()
            .anyMatch(
                model ->
                    model.getContent() != null
                        && ROLE_2.getName().equals(model.getContent().getName())));
  }

  @Test
  @DisplayName("getRoleById() should return HAL EntityModel of Role object")
  void getRoleById_ShouldReturn_EntityModelRole() {
    // Arrange
    when(mockRoleService.getRoleById(eq(1L))).thenReturn(ROLE_1);
    when(mockRoleModelAssembler.toModel(ROLE_1)).thenReturn(EntityModel.of(ROLE_1));

    // Act
    EntityModel<Role> returnedRole = roleFacade.getRoleById(1L);

    // Assert
    assertNotNull(returnedRole);
    assertNotNull(returnedRole.getContent());
    assertEquals(ROLE_1.getName(), returnedRole.getContent().getName());
    assertEquals(ROLE_1.getDescription(), returnedRole.getContent().getDescription());
  }
}
