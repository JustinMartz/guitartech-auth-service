package tech.guitar.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.dto.VerificationCodeDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.InvalidCodeException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;

@Component
public class RegistrationFacade {

  private static final String VERIFICATION_CODE_TOO_MANY_ATTEMPTS =
      "Too many attempts. Please try again in an hour.";
  private static final String REGISTRATION_LOCKED = "Registration locked.";
  private static final int MAX_CODES_SENT = 5;
  private static Duration REGISTRATION_LOCK_DURATION = Duration.ofHours(1);

  private final EmailService emailService;
  private final VerificationService verificationService;
  private final UserService userService;
  private final TokenService jwtService;
  private final PasswordService passwordService;

  public RegistrationFacade(
      EmailService emailService,
      VerificationService verificationService,
      UserService userService,
      TokenService jwtService,
      PasswordService passwordService) {
    this.emailService = emailService;
    this.verificationService = verificationService;
    this.userService = userService;
    this.jwtService = jwtService;
    this.passwordService = passwordService;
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

  public UserJwtDto completeRegistration(VerificationCodeDto dto) {
    boolean isCodeValid = verificationService.validateCode(dto.verificationCode());

    if (isCodeValid) {
      String userEmailAddress = verificationService.getEmailAddressByCode(dto.verificationCode());
      Optional<UserEntity> userEntityOptional = userService.getUserByEmailAddress(userEmailAddress);

      if (userEntityOptional.isEmpty()) {
        verificationService.invalidateUnexpiredCodes(userEmailAddress);
        throw new InvalidCodeException();
      }

      UserEntity userEntity = userEntityOptional.get();

      if (userEntity.isRegistered() == false) {
        userService.saveRegisteredUser(userEntity);
        verificationService.invalidateUnexpiredCodes(userEmailAddress);

        User user = UserMapper.toDomain(userEntity);
        String token = jwtService.generateToken(user);
        Instant expiresAt = jwtService.getTokenExpirationInstant();
        UserJwtDto response = UserMapper.toUserJwt(user, token, expiresAt);

        return response;
      } else {
        // User is already registered somehow...don't know
        // how we got here but we'll dismiss it
        throw new InvalidCodeException();
      }
    } else {
      throw new InvalidCodeException();
    }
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
}
