package tech.guitar.auth.service;

import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.entity.UserEntity;

public interface UserService {
    UserEntity registerUser(RegistrationDto dto);
}
