package tech.guitar.auth.service;

import java.util.Optional;
import org.springframework.security.core.Authentication;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.UsernameExistsException;

public interface UserService {
  User lockRegistrationForUser(User user);

  User saveUnregisteredUser(RegistrationDto dto)
      throws UsernameExistsException, EmailExistsException;

  UpdatedUserResponseDto updateUser(Authentication authentication, UpdateUserDto dto);

  GuitarTechApiMessage updateRole(
      String username, UpdateRoleDto dto, Authentication authentication);

  Optional<UserEntity> getUserByEmailAddress(String emailAddress);

  User getUserByUsername(String username);

  void deleteUser(User user);

  User saveRegisteredUser(UserEntity userEntity);
}
