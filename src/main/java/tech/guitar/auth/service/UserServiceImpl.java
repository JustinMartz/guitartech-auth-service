package tech.guitar.auth.service;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.exception.UserNotFoundException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.PasswordRepository;
import tech.guitar.auth.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

  private UserRepository userRepository;
  private PasswordRepository passwordRepository;

  private PasswordEncoder passwordEncoder;

  public UserServiceImpl(
      UserRepository userRepository,
      PasswordRepository passwordRepository,
      PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordRepository = passwordRepository;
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
    user.setEmail(dto.email());
    user.setRole(Role.PLAYER);

    UserEntity savedUser = userRepository.save(user);

    if (Objects.nonNull(dto.password())) {
      String passwordHash = passwordEncoder.encode(dto.password());
      PasswordEntity passwordEntity =
          new PasswordEntity().setPasswordHash(passwordHash).setUser(savedUser);
      passwordRepository.save(passwordEntity);
    }

    return UserMapper.toDomain(savedUser);
  }

  @Override
  public User login(LoginDto dto) {
    UserEntity user;
    Optional<UserEntity> userOptional = userRepository.findByUsername(dto.username());

    if (userOptional.isEmpty()) {
      throw new InvalidLoginException();
    } else {
      user = userOptional.get();
    }

    PasswordEntity passwordEntity = passwordRepository.findByUserId(user.getId());
    // if password exists for user then compare it
    if (!passwordEncoder.matches(dto.password(), passwordEntity.getPasswordHash())) {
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
      user.setRole(Role.fromString(dto.role()));
    }

    UserEntity updatedUser = userRepository.save(user);
    return UserMapper.toDomain(updatedUser);
  }

  @Override
  public void updatePassword(UUID externalUserId, PasswordDto password) {
    UserEntity user = userRepository.findByExternalId(externalUserId);
    // if user exists
    PasswordEntity passwordEntity = passwordRepository.findByUserId(user.getId());
    // if password exists
    String passwordHash = passwordEncoder.encode(password.password());

    passwordEntity.setPasswordHash(passwordHash);
    passwordRepository.save(passwordEntity);
  }
}
