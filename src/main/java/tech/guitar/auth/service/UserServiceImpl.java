package tech.guitar.auth.service;

import java.util.Optional;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.UserNotFoundException;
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
  public User saveUnregisteredUser(User user) {
    UserEntity unregisteredUserEntity = UserMapper.toEntity(user);
    // TODO: move role assignment to when they get registered

    UserEntity savedUser = userRepository.save(unregisteredUserEntity);

    return UserMapper.toDomain(savedUser);
  }

  public User getUserByEmailAddress(String emailAddress) {
    Optional<UserEntity> userOptional = userRepository.findByEmail(emailAddress);

    if (userOptional.isPresent()) {
      return UserMapper.toDomain(userOptional.get());
    } else {
      return null;
    }
  }

  public User getUserById(Long userId) {
    Optional<UserEntity> userOptional = userRepository.findById(userId);

    if (userOptional.isPresent()) {
      return UserMapper.toDomain(userOptional.get());
    } else {
      throw new UserNotFoundException();
    }
  }

  public boolean checkUsernameExists(String username) {
    return userRepository.existsByUsername(username);
  }

  @Override
  public User lockRegistrationForUser(User user) {
    user.withRegistrationLocked();
    UserEntity userEntity = UserMapper.toEntity(user);
    UserEntity savedUser = userRepository.save(userEntity);

    return UserMapper.toDomain(savedUser);
  }

  @Override
  public void deleteUser(User user) {
    UserEntity userEntity = UserMapper.toEntity(user);
    if (userEntity == null || userEntity.getId() == null) {
      return;
    }

    userRepository.delete(userEntity);
  }

  @Override
  public User getUserByUsername(String username) {
    Optional<UserEntity> userOptional = userRepository.findByUsername(username);

    if (userOptional.isPresent()) {
      return UserMapper.toDomain(userOptional.get());
    }

    return null;
  }

  @Override
  public User saveRegisteredUser(User user) {
    UserEntity userEntity = UserMapper.toEntity(user);
    userEntity.setRegistered(true);
    userEntity.setRegistrationLockedOn(null);
    UserEntity savedUserEntity = userRepository.save(userEntity);

    return UserMapper.toDomain(savedUserEntity);
  }

  @Override
  public User updateUsername(User user) {
    UserEntity updatedUser = UserMapper.toEntity(user);
    UserEntity savedUserEntity = userRepository.save(updatedUser);

    return UserMapper.toDomain(savedUserEntity);
  }

  @Override
  public User updateUserRoles(User user) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'updateUserRoles'");
  }
}
