package tech.guitar.auth.service;

import java.util.UUID;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.exception.UsernameExistsException;

public interface UserService {
  User registerUser(RegistrationDto dto) throws UsernameExistsException, EmailExistsException;

  User login(LoginDto dto) throws InvalidLoginException;

  User updateUser(UUID externalId, UpdateUserDto dto);
}
