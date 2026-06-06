package tech.guitar.auth.mapper;

import java.time.Instant;
import java.util.Set;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.entity.UserEntity;

public class UserMapper {
  public static User toDomain(UserEntity userEntity) {
    Set<Role> assignedRoles = RoleMapper.toDomainSet(userEntity.getRoles());
    User domainUser =
        User.builder()
            .id(userEntity.getId())
            .externalId(userEntity.getExternalId())
            .username(userEntity.getUsername())
            .email(userEntity.getEmail())
            .assignedRoles(assignedRoles)
            .isRegistered(userEntity.isRegistered())
            .registrationLockedOn(userEntity.getRegistrationLockedOn())
            .deletedAt(userEntity.getDeletedAt())
            .build();

    return domainUser;
  }

  public static UserEntity toEntity(User user) {
    UserEntity userEntity = new UserEntity();
    Set<RoleEntity> roleEntities = RoleMapper.toEntitySet(user.getAssignedRoles());
    userEntity
        .setEmail(user.getEmail())
        .setExternalId(user.getExternalId())
        .setId(user.getId())
        .setUsername(user.getUsername())
        .setRoles(roleEntities)
        .setRegistered(user.isRegistered())
        .setRegistrationLockedOn(user.getRegistrationLockedOn())
        .setDeletedAt(user.getDeletedAt());

    return userEntity;
  }

  public static UserJwtDto toUserJwt(User user, String token, Instant tokenExpiresAt) {
    UserJwtDto userJwt =
        new UserJwtDto(user.getExternalId(), user.getUsername(), token, tokenExpiresAt);

    return userJwt;
  }
}
