package tech.guitar.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;

@Component
public class RegistrationFacade {
  private static final String VERIFICATION_CODE_SENT_MESSAGE = "Verification code sent via email.";
  private static final String VERIFICATION_CODE_ERROR_MESSAGE =
      "Something went wrong when trying to send the verificaiton code via email. Please try again"
          + " later.";
  private static final String VERIFICATION_CODE_TOO_MANY_ATTEMPTS =
      "Too many attempts. Please try again in an hour.";
  private static final int MAX_CODES_SENT = 5;
  private static Duration REGISTRATION_LOCK_DURATION = Duration.ofHours(1);

  private final EmailService emailService;
  private final VerificationService verificationService;
  private final UserService userService;

  public RegistrationFacade(
      EmailService emailService, VerificationService verificationService, UserService userService) {
    this.emailService = emailService;
    this.verificationService = verificationService;
    this.userService = userService;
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
        apiMessage.setMessage("Registration locked.").setHttpStatus(HttpStatus.LOCKED);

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
        user = userService.saveUnregisteredUser(dto);
      } else {
        user = existingUser;
      }

    } else {
      user = userService.saveUnregisteredUser(dto);
    }

    verificationService.invalidateUnexpiredCodes(user.getEmail());
    String verificationCode = verificationService.generateCode();
    // TODO: try-catch here
    verificationService.saveVerificationCode(verificationCode, user.getEmail());
    try {
      emailService.sendVerificationCode(verificationCode, user.getEmail());
      apiMessage.setMessage(VERIFICATION_CODE_SENT_MESSAGE).setHttpStatus(HttpStatus.OK);

      return apiMessage;
    } catch (MailException e) {
      apiMessage
          .setMessage(VERIFICATION_CODE_ERROR_MESSAGE)
          .setHttpStatus(HttpStatus.INTERNAL_SERVER_ERROR);

      return apiMessage;
    }
  }

  private boolean checkUserForRegistrationLock(User user) {
    if (user.getRegistrationLockedOn().isAfter(Instant.now().minus(REGISTRATION_LOCK_DURATION))) {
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
}
