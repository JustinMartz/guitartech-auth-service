package tech.guitar.auth.service;

import java.util.Optional;
import java.util.UUID;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.UsernameExistsException;

public interface UserService {
  boolean initiateRegistration(RegistrationDto dto);

  User lockRegistrationForUser(User user);

  User saveUnregisteredUser(RegistrationDto dto)
      throws UsernameExistsException, EmailExistsException;

  User login(LoginDto dto);

  User updateUser(UUID externalId, UpdateUserDto dto);

  User updateRole(UUID externalId, UpdateRoleDto dto);

  void updatePassword(UUID externalUserId, PasswordDto passwordDto);

  Optional<UserEntity> getUserByEmailAddress(String emailAddress);

  void deleteUser(User user);

  User saveRegisteredUser(UserEntity userEntity);
}
