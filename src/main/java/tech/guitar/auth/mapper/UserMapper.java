package tech.guitar.auth.mapper;

import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginResponseDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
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

        return domainUser;
    }

    public static UpdatedUserResponseDto toUpdatedUserResponse(User user) {
        UpdatedUserResponseDto updatedUserResponseDto = new UpdatedUserResponseDto(user.getExternalId(),
                user.getUsername(), user.getEmail(), user.getRole().getValue());

        return updatedUserResponseDto;
    }

    public static LoginResponseDto toLoginResponse(User user, String token) {
        LoginResponseDto loginResponseDto = new LoginResponseDto(user.getExternalId(), user.getUsername(),
                user.getEmail(), user.getRole().getValue(), token);

        return loginResponseDto;
    }
}
