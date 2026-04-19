package tech.guitar.auth.service;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.exception.InvalidPasswordException;
import tech.guitar.auth.exception.UserNotFoundException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.PasswordRepository;
import tech.guitar.auth.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {
  private UserRepository userRepository;
  private PasswordRepository passwordRepository;

  private EmailService emailService;
  private VerificationService verificationService;

  private PasswordEncoder passwordEncoder;

  public UserServiceImpl(
      UserRepository userRepository,
      PasswordRepository passwordRepository,
      PasswordEncoder passwordEncoder,
      EmailService emailService,
      VerificationService verificationService) {
    this.userRepository = userRepository;
    this.passwordRepository = passwordRepository;
    this.passwordEncoder = passwordEncoder;
    this.emailService = emailService;
    this.verificationService = verificationService;
  }

  @Override
  public boolean initiateRegistration(RegistrationDto dto) {
    if (userRepository.existsByUsername(dto.username())) {
      throw new UsernameExistsException(dto.username());
    }

    if (userRepository.existsByEmail(dto.email())) {
      throw new EmailExistsException(dto.email());
    }

    String verificationCode = verificationService.generateCode();
    verificationService.saveVerificationCode(verificationCode, dto.email());

    try {
      emailService.sendVerificationCode(verificationCode, dto.email());
      return true;
    } catch (MailException e) {
      return false;
    }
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

    Optional<PasswordEntity> passwordOptional = passwordRepository.findByUserId(user.getId());

    if (passwordOptional.isPresent()) {
      PasswordEntity passwordEntity = passwordOptional.get();
      String existingPasswordHash = passwordEntity.getPasswordHash();
      boolean isNotMatch = !passwordEncoder.matches(dto.password(), existingPasswordHash);
      if (isNotMatch) {
        throw new InvalidLoginException();
      }
    }

    return UserMapper.toDomain(user);
  }

  @Override
  public User updateUser(UUID externalId, UpdateUserDto dto) {
    Optional<UserEntity> userOptional = userRepository.findByExternalId(externalId);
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
    return UserMapper.toDomain(updatedUser);
  }

  @Override
  public User updateRole(UUID externalId, UpdateRoleDto dto) {
    Optional<UserEntity> userOptional = userRepository.findByExternalId(externalId);
    UserEntity existingUser;

    if (userOptional.isPresent()) {
      existingUser = userOptional.get();
    } else {
      throw new UserNotFoundException();
    }

    boolean isDifferentRole =
        Role.fromString(dto.role()) != Role.fromString(existingUser.getRole());

    if (isDifferentRole) {
      existingUser.setRole(Role.fromString(dto.role()));
      userRepository.save(existingUser);
    }

    return UserMapper.toDomain(existingUser);
  }

  @Override
  public void updatePassword(UUID externalUserId, PasswordDto password) {
    Optional<UserEntity> userOptional = userRepository.findByExternalId(externalUserId);
    UserEntity userEntity;

    if (userOptional.isEmpty()) {
      throw new UserNotFoundException();
    } else {
      userEntity = userOptional.get();
    }

    Optional<PasswordEntity> passwordOptional = passwordRepository.findByUserId(userEntity.getId());

    if (passwordOptional.isPresent()) {
      PasswordEntity passwordEntity = passwordOptional.get();
      boolean isMatch =
          passwordEncoder.matches(password.password(), passwordEntity.getPasswordHash());
      if (isMatch) {
        throw new InvalidPasswordException();
      } else {
        String dtoPasswordHash = passwordEncoder.encode(password.password());
        passwordEntity.setPasswordHash(dtoPasswordHash);
        passwordRepository.save(passwordEntity);
      }
    }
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
}
