package tech.guitar.auth.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import tech.guitar.auth.domain.Entitlement;
import tech.guitar.auth.domain.Role;

class RoleModelAssemblerTest {

  private final RoleModelAssembler assembler = new RoleModelAssembler();

  @Test
  @DisplayName("toModel() should correctly wrap Role and append HATEOAS links")
  void toModel_ShouldWrapRoleAndAddLinks() {
    // Arrange
    Entitlement entitlement =
        new Entitlement(1L, UUID.randomUUID().toString(), UUID.randomUUID().toString());
    Role role =
        new Role(
            1L, UUID.randomUUID().toString(), UUID.randomUUID().toString(), Set.of(entitlement));

    // Act
    EntityModel<Role> model = assembler.toModel(role);

    // Assert
    assertNotNull(model);
    assertEquals(role, model.getContent());
    assertEquals(role.getName(), model.getContent().getName());
    assertTrue(model.hasLinks(), "The model should contain links");

    Link selfLink = model.getRequiredLink("self");
    assertEquals("/roles/1", selfLink.getHref());

    Link rolesLink = model.getRequiredLink("roles");
    assertEquals("/roles", rolesLink.getHref());
  }
}
