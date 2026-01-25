package tech.guitar.auth.service;

import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.exception.UserNotFoundException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

  private UserRepository userRepository;

  private PasswordEncoder passwordEncoder;

  public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public User registerUser(RegistrationDto dto) {

    if (userRepository.existsByUsername(dto.username())) {
      throw new UsernameExistsException(dto.username());
    }

    if (userRepository.existsByEmail(dto.email())) {
      throw new EmailExistsException(dto.email());
    }

    UserEntity user = new UserEntity();
    user.setExternalId(UUID.randomUUID());
    user.setUsername(dto.username());
    user.setPasswordHash(passwordEncoder.encode(dto.password()));
    user.setEmail(dto.email());
    user.setRole("PLAYER");

    return UserMapper.toDomain(userRepository.save(user));
  }

  @Override
  public User login(LoginDto dto) {
    UserEntity user = findUserByUsernameOrEmail(dto.usernameOrEmail());

    if (user == null) {
      throw new InvalidLoginException();
    }

    if (!passwordEncoder.matches(dto.password(), user.getPasswordHash())) {
      throw new InvalidLoginException();
    }

    return UserMapper.toDomain(user);
  }

  @Override
  public User updateUser(UUID externalId, UpdateUserDto dto) {
    UserEntity user = userRepository.findByExternalId(externalId);

    if (user == null) {
      throw new UserNotFoundException();
    }

    if (dto.username() != null && !dto.username().equals(user.getUsername())) {
      if (userRepository.existsByUsername(dto.username())) {
        throw new UsernameExistsException(dto.username());
      }
      user.setUsername(dto.username());
    }

    if (dto.email() != null && !dto.email().equals(user.getEmail())) {
      if (userRepository.existsByEmail(dto.email())) {
        throw new EmailExistsException(dto.email());
      }
      user.setEmail(dto.email());
    }

    if (dto.role() != null) {
      user.setRole(dto.role());
    }

    UserEntity updatedUser = userRepository.save(user);
    return UserMapper.toDomain(updatedUser);
  }

  private UserEntity findUserByUsernameOrEmail(String usernameOrEmail) {
    return userRepository
        .findByUsername(usernameOrEmail)
        .orElseGet(() -> userRepository.findByEmail(usernameOrEmail));
  }

  @Override
  public void updatePassword(UUID externalId, PasswordDto passwordDto) {
    UserEntity user = userRepository.findByExternalId(externalId);

    if (user == null) {
      throw new UserNotFoundException();
    }

    user.setPasswordHash(passwordEncoder.encode(passwordDto.password()));
    user.setPasswordUpdatedOn(Instant.now());
    userRepository.save(user);
  }
}
