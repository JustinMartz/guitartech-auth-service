package tech.guitar.auth.service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.inject.Inject;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

  private UserRepository userRepository;

  private PasswordEncoder passwordEncoder;

  @Inject
  public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public User registerUser(RegistrationDto dto)
      throws UsernameExistsException, EmailExistsException {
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
    UserEntity user = findUserByExternalId(externalId);

    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }

    if (dto.username() != null && !dto.username().equals(user.getUsername())) {
      if (userRepository.existsByUsername(dto.username())) {
        throw new IllegalArgumentException("Username already exists");
      }
      user.setUsername(dto.username());
    }

    if (dto.email() != null && !dto.email().equals(user.getEmail())) {
      if (userRepository.existsByEmail(dto.email())) {
        throw new IllegalArgumentException("Email already exists");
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

  private UserEntity findUserByExternalId(UUID externalId) {
    return userRepository.findByExternalId(externalId);
  }
}
