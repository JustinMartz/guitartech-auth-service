package tech.guitar.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.InvalidPasswordException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.PasswordMapper;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.PasswordRepository;

@Component
public class UserFacade {
  private static final String VERIFICATION_CODE_TOO_MANY_ATTEMPTS =
      "Too many attempts. Please try again in an hour.";
  private static final String REGISTRATION_LOCKED = "Registration locked.";
  private static final int MAX_CODES_SENT = 5;
  private static Duration REGISTRATION_LOCK_DURATION = Duration.ofHours(1);
  private static final String PASSWORD_UPDATED_SUCCESS_MESSAGE = "Password updated successfully.";
  private static final String ACCESS_DENIED_EXCEPTION_MESSAGE =
      "Cannot update passwords for other users.";

  private final EmailService emailService;
  private final VerificationService verificationService;
  private final UserService userService;
  private final PasswordService passwordService;

  private PasswordRepository passwordRepository;

  private PasswordEncoder passwordEncoder;

  public UserFacade(
      EmailService emailService,
      VerificationService verificationService,
      UserService userService,
      PasswordService passwordService,
      PasswordRepository passwordRepository,
      PasswordEncoder passwordEncoder) {
    this.emailService = emailService;
    this.verificationService = verificationService;
    this.userService = userService;
    this.passwordService = passwordService;
    this.passwordRepository = passwordRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public GuitarTechApiMessage initiateRegistration(RegistrationDto dto) {
    Optional<UserEntity> userOptional = userService.getUserByEmailAddress(dto.email());
    GuitarTechApiMessage apiMessage = new GuitarTechApiMessage(null, null);
    User user = null;

    if (userOptional.isPresent()) {
      UserEntity userEntity = userOptional.get();
      User existingUser = UserMapper.toDomain(userEntity);
      checkUserNotAlreadyRegistered(existingUser, dto);
      boolean isUserLocked = false;
      if (existingUser.getRegistrationLockedOn() != null) {
        isUserLocked = checkUserForRegistrationLock(existingUser);
      }

      if (isUserLocked) {
        apiMessage.setMessage(REGISTRATION_LOCKED).setHttpStatus(HttpStatus.LOCKED);

        return apiMessage;
      }

      int codesCount = verificationService.getCountOfRecentCodes(existingUser.getEmail());
      boolean isUserAtMaxAttempts = codesCount == MAX_CODES_SENT;
      if (isUserAtMaxAttempts) {
        userService.lockRegistrationForUser(existingUser);
        verificationService.invalidateUnexpiredCodes(existingUser.getEmail());
        apiMessage.setMessage(VERIFICATION_CODE_TOO_MANY_ATTEMPTS).setHttpStatus(HttpStatus.LOCKED);

        return apiMessage;
      }

      // User exists but is not registered and has no recent attempts
      // so we treat as new user
      if (codesCount == 0) {
        userService.deleteUser(existingUser);
        passwordService.deletePasswordByUser(existingUser);
        user = userService.saveUnregisteredUser(dto);
        Password password = new Password().setPassword(dto.password()).setUser(user);
        passwordService.savePassword(password);
      } else {
        user = existingUser;
      }

    } else {
      user = userService.saveUnregisteredUser(dto);
      Password password = new Password().setPassword(dto.password()).setUser(user);
      passwordService.savePassword(password);
    }

    verificationService.invalidateUnexpiredCodes(user.getEmail());
    String verificationCode = verificationService.generateCode();
    verificationService.saveVerificationCode(verificationCode, user.getEmail());
    apiMessage = emailService.sendVerificationCode(verificationCode, user.getEmail());

    return apiMessage;
  }

  private boolean checkUserForRegistrationLock(User user) {
    if (user.getRegistrationLockedOn().isBefore(Instant.now().minus(REGISTRATION_LOCK_DURATION))) {
      return false;
    }

    return true;
  }

  private void checkUserNotAlreadyRegistered(User user, RegistrationDto dto) {
    if (user.isRegistered()) {
      if (user.getUsername().equals(dto.username())) {
        throw new UsernameExistsException(dto.username());
      }

      if (user.getEmail().equals(dto.email())) {
        throw new EmailExistsException(dto.email());
      }
    }
  }

  public Password savePassword(Password password) {
    String passwordHash = passwordEncoder.encode(password.getPassword());
    PasswordEntity passwordEntity = PasswordMapper.toEntity(password);
    passwordEntity.setPasswordHash(passwordHash);

    try {
      PasswordEntity savedPasswordEntity = passwordRepository.save(passwordEntity);
      return PasswordMapper.toDomain(savedPasswordEntity);
    } catch (Exception e) {
      // TODO: Actual DB exception -> DatabaseException
      // throw new DatabaseException(e)
      System.out.println(e);
      return null;
    }
  }

  public void deletePasswordByUser(User user) {
    UserEntity userEntity = UserMapper.toEntity(user);
    passwordRepository.deleteByUser(userEntity);
  }

  public boolean checkPasswordMatchesDto(Long userId, String password) {
    Optional<PasswordEntity> passwordEntityOptional = passwordRepository.findByUserId(userId);

    if (passwordEntityOptional.isPresent()) {
      PasswordEntity passwordEntity = passwordEntityOptional.get();
      String existingPasswordHash = passwordEntity.getPasswordHash();
      boolean isPasswordMatch = passwordEncoder.matches(password, existingPasswordHash);

      if (isPasswordMatch) {
        return true;
      }
    }

    return false;
  }

  public GuitarTechApiMessage updatePassword(
      String userIdString, Authentication authentication, PasswordDto newPassword) {
    Long authenticatedUserId = Long.parseLong(authentication.getName());
    Long userId = Long.parseLong(userIdString);

    if (authenticatedUserId != userId) {
      throw new AccessDeniedException(ACCESS_DENIED_EXCEPTION_MESSAGE);
    }

    Optional<PasswordEntity> passwordEntityOptional = passwordRepository.findByUserId(userId);

    if (passwordEntityOptional.isPresent()) {
      PasswordEntity passwordEntity = passwordEntityOptional.get();
      boolean passwordMatchesDto =
          passwordEncoder.matches(newPassword.password(), passwordEntity.getPasswordHash());
      if (passwordMatchesDto == false) {
        String dtoPasswordHash = passwordEncoder.encode(newPassword.password());
        passwordEntity.setPasswordHash(dtoPasswordHash);
        passwordRepository.save(passwordEntity);

        return new GuitarTechApiMessage(PASSWORD_UPDATED_SUCCESS_MESSAGE, HttpStatus.OK);
      }
    }

    throw new InvalidPasswordException();
  }
}
