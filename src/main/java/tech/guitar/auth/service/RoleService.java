package tech.guitar.auth.service;

import java.util.Set;
import tech.guitar.auth.domain.Role;

public interface RoleService {
  Role getRoleByName(String roleName);

  Set<Role> getAllRoles();

  Role createRole(Role role);

  Role updateRole(Role role);

  void deleteRole(Role role);
}
