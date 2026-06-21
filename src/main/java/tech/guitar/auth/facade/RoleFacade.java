package tech.guitar.auth.facade;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Component;
import tech.guitar.auth.controller.RoleController;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.mapper.RoleModelAssembler;
import tech.guitar.auth.service.RoleService;

@Component
public class RoleFacade {
  private final RoleService roleService;
  private final RoleModelAssembler roleModelAssembler;

  public RoleFacade(RoleService roleService, RoleModelAssembler roleModelAssembler) {
    this.roleService = roleService;
    this.roleModelAssembler = roleModelAssembler;
  }

  public CollectionModel<EntityModel<Role>> getAllRoles() {
    Set<Role> roles = roleService.getAllRoles();
    Set<EntityModel<Role>> rolesWithLinks =
        roles.stream().map(roleModelAssembler::toModel).collect(Collectors.toSet());

    return CollectionModel.of(
        rolesWithLinks, linkTo(methodOn(RoleController.class).getAllRoles()).withSelfRel());
  }

  public EntityModel<Role> getRoleById(Long id) {
    Role role = roleService.getRoleById(id);

    return roleModelAssembler.toModel(role);
  }
}
