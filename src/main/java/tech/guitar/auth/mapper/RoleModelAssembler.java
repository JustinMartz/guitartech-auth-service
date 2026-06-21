package tech.guitar.auth.mapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import tech.guitar.auth.controller.RoleController;
import tech.guitar.auth.domain.Role;

@Component
public class RoleModelAssembler implements RepresentationModelAssembler<Role, EntityModel<Role>> {

  @Override
  public EntityModel<Role> toModel(Role role) {
    return EntityModel.of(
        role,
        linkTo(methodOn(RoleController.class).getRoleById(role.getId())).withSelfRel(),
        linkTo(methodOn(RoleController.class).getAllRoles()).withRel("roles"));
  }
}
