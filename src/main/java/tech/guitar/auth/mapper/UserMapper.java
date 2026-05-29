package tech.guitar.auth.mapper;

import java.time.Instant;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;

public class UserMapper {
  public static User toDomain(UserEntity user) {
    User domainUser = new User();
    domainUser.setId(user.getId());
    domainUser.setExternalId(user.getExternalId());
    domainUser.setUsername(user.getUsername());
    domainUser.setEmail(user.getEmail());
    domainUser.setRole(Role.fromString(user.getRole()));
    domainUser.setPaidUser(user.isPaidUser());
    domainUser.setRegistered(user.isRegistered());
    domainUser.setRegistrationLockedOn(user.getRegistrationLockedOn());
    domainUser.setDeletedAt(user.getDeletedAt());

    return domainUser;
  }

  public static UserEntity toEntity(User user) {
    UserEntity userEntity = new UserEntity();
    userEntity
        .setEmail(user.getEmail())
        .setExternalId(user.getExternalId())
        .setId(user.getId())
        .setUsername(user.getUsername())
        .setRole(user.getRole())
        .setRegistered(user.isRegistered())
        .setRegistrationLockedOn(user.getRegistrationLockedOn())
        .setPaidUser(user.isPaidUser())
        .setDeletedAt(user.getDeletedAt());

    return userEntity;
  }

  public static UpdatedUserResponseDto toUpdatedUserResponse(UserEntity userEntity) {
    UpdatedUserResponseDto updatedUserResponseDto =
        new UpdatedUserResponseDto(
            userEntity.getExternalId(),
            userEntity.getUsername(),
            userEntity.getEmail(),
            userEntity.getRole());

    return updatedUserResponseDto;
  }

  public static UserJwtDto toUserJwt(User user, String token, Instant tokenExpiresAt) {
    UserJwtDto userJwt = new UserJwtDto(user.getId(), user.getUsername(), token, tokenExpiresAt);

    return userJwt;
  }
}
