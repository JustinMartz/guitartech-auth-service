package tech.guitar.auth.service;

import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.RegistrationDto;

public interface UserService {
    User registerUser(RegistrationDto dto);
    User login(LoginDto dto);
}
