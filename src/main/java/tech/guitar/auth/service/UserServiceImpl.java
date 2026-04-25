package tech.guitar.auth.service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.UserNotFoundException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {
  private static final String GRANTED_AUTHORITY_ROLE_ADMIN = "ROLE_ADMIN";
  private static final String ACCESS_DENIED_EXCEPTION_MESSAGE = "Only admins can update roles.";
  private static final String ROLE_UPDATED_SUCCESS_MESSAGE = "Role updated successfully.";

  private UserRepository userRepository;

  public UserServiceImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public User saveUnregisteredUser(RegistrationDto dto) {
    UserEntity user = new UserEntity();
    user.setExternalId(UUID.randomUUID());
    user.setUsername(dto.username());
    user.setEmail(dto.email());
    user.setRole(Role.PLAYER);
    user.setRegistered(false);

    UserEntity savedUser = userRepository.save(user);

    return UserMapper.toDomain(savedUser);
  }

  @Override
  public UpdatedUserResponseDto updateUser(Authentication authentication, UpdateUserDto dto) {
    Long authenticatedUserId = Long.parseLong(authentication.getName());
    Optional<UserEntity> userOptional = userRepository.findById(authenticatedUserId);
    UserEntity userEntity;

    if (userOptional.isEmpty()) {
      throw new UserNotFoundException();
    } else {
      userEntity = userOptional.get();
    }

    if (dto.username() != null && !dto.username().equals(userEntity.getUsername())) {
      if (userRepository.existsByUsername(dto.username())) {
        throw new UsernameExistsException(dto.username());
      }
      userEntity.setUsername(dto.username());
    }

    if (dto.email() != null && !dto.email().equals(userEntity.getEmail())) {
      if (userRepository.existsByEmail(dto.email())) {
        throw new EmailExistsException(dto.email());
      }
      userEntity.setEmail(dto.email());
    }

    UserEntity updatedUser = userRepository.save(userEntity);

    return UserMapper.toUpdatedUserResponse(updatedUser);
  }

  @Override
  public GuitarTechApiMessage updateRole(String username, UpdateRoleDto dto, Authentication authentication) {
    boolean isAdmin =
        authentication.getAuthorities().stream()
            .anyMatch(auth -> GRANTED_AUTHORITY_ROLE_ADMIN.equals(auth.getAuthority()));

    if (!isAdmin) {
      throw new AccessDeniedException(ACCESS_DENIED_EXCEPTION_MESSAGE);
    }

    Optional<UserEntity> userEntityOptional = userRepository.findByUsername(username);
    UserEntity existingUser;

    if (userEntityOptional.isPresent()) {
      existingUser = userEntityOptional.get();
    } else {
      throw new UserNotFoundException();
    }

    boolean isDifferentRole =
        Role.fromString(dto.role()) != Role.fromString(existingUser.getRole());

    if (isDifferentRole) {
      existingUser.setRole(Role.fromString(dto.role()));
      userRepository.save(existingUser);
    }

    return new GuitarTechApiMessage(ROLE_UPDATED_SUCCESS_MESSAGE, HttpStatus.OK);
  }

  public Optional<UserEntity> getUserByEmailAddress(String emailAddress) {
    Optional<UserEntity> userOptional = userRepository.findByEmail(emailAddress);

    return userOptional;
  }

  @Override
  public User lockRegistrationForUser(User user) {
    user.setRegistrationLockedOn(Instant.now());
    UserEntity userEntity = UserMapper.toEntity(user);
    UserEntity savedUser = userRepository.save(userEntity);

    return UserMapper.toDomain(savedUser);
  }

  @Override
  public void deleteUser(User user) {
    UserEntity userEntity = UserMapper.toEntity(user);
    if (userEntity == null) {
      return;
    }

    userRepository.delete(userEntity);
  }

  @Override
  public User saveRegisteredUser(UserEntity userEntity) {
    userEntity.setRegistered(true);
    userEntity.setRegistrationLockedOn(null);
    UserEntity savedUserEntity = userRepository.save(userEntity);

    return UserMapper.toDomain(savedUserEntity);
  }

  @Override
  public User getUserByUsername(String username) {
    Optional<UserEntity> userOptional = userRepository.findByUsername(username);

    if (userOptional.isPresent()) {
      return UserMapper.toDomain(userOptional.get());
    }

    return null;
  }
}
