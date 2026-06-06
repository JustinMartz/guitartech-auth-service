package tech.guitar.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.InvalidPasswordException;
import tech.guitar.auth.exception.UsernameExistsException;

@Component
public class UserFacade {
  private static final String VERIFICATION_CODE_TOO_MANY_ATTEMPTS =
      "Too many attempts. Please try again in an hour.";
  private static final String REGISTRATION_LOCKED = "Registration locked.";
  private static final int MAX_CODES_SENT = 5;
  private static Duration REGISTRATION_LOCK_DURATION = Duration.ofHours(1);

  private final EmailService emailService;
  private final VerificationService verificationService;
  private final UserService userService;
  private final PasswordService passwordService;

  public UserFacade(
      EmailService emailService,
      VerificationService verificationService,
      UserService userService,
      PasswordService passwordService) {
    this.emailService = emailService;
    this.verificationService = verificationService;
    this.userService = userService;
    this.passwordService = passwordService;
  }

  public GuitarTechApiMessage initiateRegistration(RegistrationDto dto) {
    // 1. check user is already saved by email address
    User existingUser = userService.getUserByEmailAddress(dto.email());
    GuitarTechApiMessage apiMessage = new GuitarTechApiMessage(null, null);
    User unregisteredUser =
        User.builder()
            .username(dto.username())
            .email(dto.email())
            .externalId(UUID.randomUUID())
            .isRegistered(false)
            .build();

    if (existingUser != null) {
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
        User unregisteredUserWithId = userService.saveUnregisteredUser(unregisteredUser);
        Password password =
            new Password().setPassword(dto.password()).setUser(unregisteredUserWithId);
        passwordService.savePassword(password);
      } else {
        unregisteredUser = existingUser;
      }

    } else {
      User unregisteredUserWithId = userService.saveUnregisteredUser(unregisteredUser);
      Password password =
          new Password().setPassword(dto.password()).setUser(unregisteredUserWithId);
      passwordService.savePassword(password);
    }

    verificationService.invalidateUnexpiredCodes(dto.email());
    String verificationCode = verificationService.generateCode();
    verificationService.saveVerificationCode(verificationCode, dto.email());
    apiMessage = emailService.sendVerificationCode(verificationCode, dto.email());

    return apiMessage;
  }

  private boolean checkUserForRegistrationLock(User user) {
    if (user.getRegistrationLockedOn().isBefore(Instant.now().minus(REGISTRATION_LOCK_DURATION))) {
      return false;
    }

    return true;
  }

  public UpdatedUserResponseDto updateUsername(Authentication authentication, UpdateUserDto dto) {
    if (userService.checkUsernameExists(dto.username())) {
      throw new UsernameExistsException(dto.username());
    }

    Long authenticatedUserId = Long.parseLong(authentication.getName());
    User existingUser = userService.getUserById(authenticatedUserId);
    existingUser.withNewUsername(dto.username());

    User updatedUser = userService.updateUsername(existingUser);

    return new UpdatedUserResponseDto(updatedUser.getUsername(), updatedUser.getEmail());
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

  public void updatePassword(
      String userIdString, Authentication authentication, PasswordDto newPassword) {
    Long toUserId = Long.parseLong(userIdString);
    Long fromUserId = Long.parseLong(authentication.getName());

    if (toUserId != fromUserId) {
      throw new InvalidPasswordException();
    }

    passwordService.updatePassword(toUserId, newPassword);

    return;
  }
}
