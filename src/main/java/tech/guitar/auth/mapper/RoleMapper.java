package tech.guitar.auth.mapper;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import tech.guitar.auth.domain.Entitlement;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.entity.EntitlementEntity;
import tech.guitar.auth.entity.RoleEntity;

public class RoleMapper {
  public static Role toDomain(RoleEntity roleEntity) {
    Set<Entitlement> domainEntitlements;
    if (roleEntity.getEntitlements() == null) {
      domainEntitlements = Set.of();
    } else {
      domainEntitlements =
          roleEntity.getEntitlements().stream()
              .map(
                  entitlement ->
                      new Entitlement(
                          entitlement.getId(), entitlement.getName(), entitlement.getDescription()))
              .collect(Collectors.toSet());
    }

    Role role =
        new Role(
            roleEntity.getId(),
            roleEntity.getName(),
            roleEntity.getDescription(),
            domainEntitlements);

    return role;
  }

  public static Set<Role> toDomainSet(Set<RoleEntity> roleEntities) {
    Set<Role> domainRoles =
        roleEntities.stream()
            .map(
                (roleEntity) -> {
                  Set<Entitlement> domainEntitlements =
                      roleEntity.getEntitlements().stream()
                          .map(
                              ent ->
                                  new Entitlement(ent.getId(), ent.getName(), ent.getDescription()))
                          .collect(Collectors.toSet());

                  return new Role(
                      roleEntity.getId(),
                      roleEntity.getName(),
                      roleEntity.getDescription(),
                      domainEntitlements);
                })
            .collect(Collectors.toSet());

    return domainRoles;
  }

  public static Set<RoleEntity> toEntitySet(Set<Role> domainRoles) {
    Set<RoleEntity> roleEntities =
        domainRoles.stream()
            .map(
                (domainRole) -> {
                  Set<EntitlementEntity> entitlementEntities =
                      domainRoles.stream()
                          .map(
                              entitlement ->
                                  new EntitlementEntity(
                                      entitlement.getId(),
                                      entitlement.getName(),
                                      entitlement.getDescription()))
                          .collect(Collectors.toSet());

                  return new RoleEntity(
                      domainRole.getId(),
                      domainRole.getName(),
                      domainRole.getDescription(),
                      entitlementEntities);
                })
            .collect(Collectors.toSet());

    return roleEntities;
  }
}
