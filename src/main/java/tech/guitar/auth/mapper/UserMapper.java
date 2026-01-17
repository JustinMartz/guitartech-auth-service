package tech.guitar.auth.mapper;

import tech.guitar.auth.domain.User;
import tech.guitar.auth.entity.UserEntity;

public class UserMapper {
    public static User toDomain(UserEntity user) {
        User domainUser = new User();
        domainUser.setId(user.getId());
        domainUser.setExternalId(user.getExternalId());
        domainUser.setUsername(user.getUsername());
        domainUser.setEmail(user.getEmail());
        domainUser.setRole(user.getRole());
        domainUser.setPaidUser(user.isPaidUser());

        return domainUser;
    }
}
