package tech.guitar.auth.service;

import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.exception.InvalidRoleException;
import tech.guitar.auth.mapper.RoleMapper;
import tech.guitar.auth.repository.RoleRepository;

@Service
public class RoleServiceImpl implements RoleService {
  private final RoleRepository roleRepository;

  public RoleServiceImpl(RoleRepository roleRepository) {
    this.roleRepository = roleRepository;
  }

  @Override
  public Role getRoleByName(String roleName) {
    Optional<RoleEntity> roleEntityOptional = roleRepository.findByName(roleName);

    if (roleEntityOptional.isPresent()) {
      return RoleMapper.toDomain(roleEntityOptional.get());
    } else {
      throw new InvalidRoleException(roleName);
    }
  }

  @Override
  public Set<Role> getAllRoles() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'getAllRoles'");
  }

  @Override
  public Role createRole(Role role) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'createRole'");
  }

  @Override
  public Role updateRole(Role role) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'updateRole'");
  }

  @Override
  public void deleteRole(Role role) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'deleteRole'");
  }
}
