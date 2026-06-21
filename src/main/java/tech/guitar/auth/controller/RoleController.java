package tech.guitar.auth.controller;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.facade.RoleFacade;

@RestController
@RequestMapping("/roles")
public class RoleController {
  private static final String ROLE_READ_ENTITLEMENT =
      "hasAuthority('guitartech-auth-service.role.read')";

  private final RoleFacade roleFacade;

  public RoleController(RoleFacade roleFacade) {
    this.roleFacade = roleFacade;
  }

  @GetMapping
  @PreAuthorize(ROLE_READ_ENTITLEMENT)
  public CollectionModel<EntityModel<Role>> getAllRoles() {
    CollectionModel<EntityModel<Role>> roles = roleFacade.getAllRoles();

    return roles;
  }

  @GetMapping("/{id}")
  @PreAuthorize(ROLE_READ_ENTITLEMENT)
  public EntityModel<Role> getRoleById(@PathVariable Long id) {
    EntityModel<Role> role = roleFacade.getRoleById(id);

    return role;
  }
}
