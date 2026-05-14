package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.dto.VerificationCodeDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.InvalidCodeException;
import tech.guitar.auth.exception.UsernameExistsException;

@DisplayName("RegistrationFacade")
@ExtendWith(MockitoExtension.class)
public class RegistrationFacadeTest {
  private static final String USERNAME = "gary";
  private static final String DIFFERENT_USERNAME = "megagary";
  private static final String EMAIL = "gary@google.com";
  private static final String PASSWORD = "Megadude#13";

  private static final String GENERATED_CODE = "A1B2C3";
  private static final String INVALID_CODE = "D4E5F6";
  private static final String VERIFICATION_CODE_SENT_MESSAGE = "Verification code sent via email.";
  private static final String REGISTRATION_LOCKED = "Registration locked.";
  private static final String VERIFICATION_CODE_TOO_MANY_ATTEMPTS =
      "Too many attempts. Please try again in an hour.";
  private static final int MAX_CODES_SENT = 5;
  private static final String INVALID_CODE_MESSAGE =
      "That verification code is invalid. Please try again.";

  @Mock private EmailService mockEmailService;
  @Mock private VerificationService mockVerificationService;
  @Mock private UserService mockUserService;
  @Mock private TokenService mockTokenService;
  @Mock private PasswordService mockPasswordService;

  @InjectMocks private RegistrationFacade registrationFacade;

  // initiateRegistration()

  @Test
  @DisplayName("initiateRegistration() should initiate when valid DTO and no existing user")
  void initiateRegistrationShouldInitiateWhenValidDto() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    Optional<UserEntity> userEntityOptional = Optional.empty();
    User savedUnregisteredUser =
        new User().setEmail(dto.email()).setRegistered(false).setUsername(dto.username()).setId(1L);
    GuitarTechApiMessage apiMessage =
        new GuitarTechApiMessage(VERIFICATION_CODE_SENT_MESSAGE, HttpStatus.OK);

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(userEntityOptional);
    when(mockUserService.saveUnregisteredUser(eq(dto))).thenReturn(savedUnregisteredUser);
    when(mockVerificationService.generateCode()).thenReturn(GENERATED_CODE);
    when(mockEmailService.sendVerificationCode(
            eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail())))
        .thenReturn(apiMessage);

    // Act
    GuitarTechApiMessage returnedApiMessage = registrationFacade.initiateRegistration(dto);

    // Assert
    assertNotNull(returnedApiMessage);
    assertEquals(HttpStatus.OK.value(), returnedApiMessage.getHttpStatus());
    assertEquals(VERIFICATION_CODE_SENT_MESSAGE, returnedApiMessage.getMessage());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));
    verify(mockUserService).saveUnregisteredUser(eq(dto));
    verify(mockPasswordService).savePassword(any());
    verify(mockVerificationService).invalidateUnexpiredCodes(eq(savedUnregisteredUser.getEmail()));
    verify(mockVerificationService).generateCode();
    verify(mockVerificationService)
        .saveVerificationCode(eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail()));
    verify(mockEmailService)
        .sendVerificationCode(eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail()));

    verify(mockVerificationService, times(0)).getCountOfRecentCodes(any());
    verify(mockUserService, times(0)).lockRegistrationForUser(any());
    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
  }

  @Test
  @DisplayName("iniateRegistration() should initiate again when unregistered user exists")
  void initateRegistrationShouldInitiateAgainWhenUnregisteredUserExists() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    Optional<UserEntity> userEntityOptional =
        Optional.of(
            new UserEntity()
                .setUsername(dto.username())
                .setEmail(dto.email())
                .setRole(Role.PLAYER));
    User savedUnregisteredUser =
        new User().setEmail(dto.email()).setRegistered(false).setUsername(dto.username()).setId(1L);
    GuitarTechApiMessage apiMessage =
        new GuitarTechApiMessage(VERIFICATION_CODE_SENT_MESSAGE, HttpStatus.OK);

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(userEntityOptional);
    when(mockVerificationService.generateCode()).thenReturn(GENERATED_CODE);
    when(mockEmailService.sendVerificationCode(
            eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail())))
        .thenReturn(apiMessage);
    when(mockVerificationService.getCountOfRecentCodes(eq(savedUnregisteredUser.getEmail())))
        .thenReturn(1);

    // Act
    GuitarTechApiMessage returnedApiMessage = registrationFacade.initiateRegistration(dto);

    // Assert
    assertNotNull(returnedApiMessage);
    assertNotEquals(REGISTRATION_LOCKED, returnedApiMessage.getMessage());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));
    verify(mockVerificationService).invalidateUnexpiredCodes(eq(savedUnregisteredUser.getEmail()));
    verify(mockVerificationService).generateCode();
    verify(mockVerificationService)
        .saveVerificationCode(eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail()));
    verify(mockEmailService)
        .sendVerificationCode(eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail()));
    verify(mockVerificationService).getCountOfRecentCodes(eq(savedUnregisteredUser.getEmail()));

    verify(mockPasswordService, times(0)).savePassword(any());
    verify(mockUserService, times(0)).saveUnregisteredUser(eq(dto));
    verify(mockUserService, times(0)).lockRegistrationForUser(any());
    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
  }

  @Test
  @DisplayName("initiateRegistration() should lock user when max attempts reached")
  void initiateRegistrationShouldLockUserWhenMaxAttempts() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    Optional<UserEntity> userEntityOptional =
        Optional.of(
            new UserEntity()
                .setUsername(dto.username())
                .setEmail(dto.email())
                .setRole(Role.PLAYER)
                .setRegistrationLockedOn(Instant.now().minus(Duration.ofHours(2))));
    User savedUnregisteredUser =
        new User().setEmail(dto.email()).setRegistered(false).setUsername(dto.username()).setId(1L);

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(userEntityOptional);
    when(mockVerificationService.getCountOfRecentCodes(eq(savedUnregisteredUser.getEmail())))
        .thenReturn(MAX_CODES_SENT);

    // Act
    GuitarTechApiMessage returnedApiMessage = registrationFacade.initiateRegistration(dto);

    // Assert
    assertNotNull(returnedApiMessage);
    assertEquals(VERIFICATION_CODE_TOO_MANY_ATTEMPTS, returnedApiMessage.getMessage());
    assertEquals(HttpStatus.LOCKED.value(), returnedApiMessage.getHttpStatus());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));
    verify(mockVerificationService).getCountOfRecentCodes(eq(savedUnregisteredUser.getEmail()));
    verify(mockVerificationService).invalidateUnexpiredCodes(eq(savedUnregisteredUser.getEmail()));
    verify(mockUserService).lockRegistrationForUser(any());

    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
    verify(mockUserService, times(0)).saveUnregisteredUser(eq(dto));
    verify(mockPasswordService, times(0)).savePassword(any());
    verify(mockVerificationService, times(0)).generateCode();
    verify(mockVerificationService, times(0))
        .saveVerificationCode(eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail()));
    verify(mockEmailService, times(0))
        .sendVerificationCode(eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail()));
  }

  @Test
  @DisplayName("initiateRegistration() should send message when registration locked")
  void initiateRegistrationShouldSendMessageWhenRegistrationLocked() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    Optional<UserEntity> userEntityOptional =
        Optional.of(
            new UserEntity()
                .setUsername(dto.username())
                .setEmail(dto.email())
                .setRole(Role.PLAYER)
                .setRegistrationLockedOn(Instant.now()));

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(userEntityOptional);

    // Act
    GuitarTechApiMessage returnedApiMessage = registrationFacade.initiateRegistration(dto);

    // Assert
    assertNotNull(returnedApiMessage);
    assertEquals(REGISTRATION_LOCKED, returnedApiMessage.getMessage());
    assertEquals(HttpStatus.LOCKED.value(), returnedApiMessage.getHttpStatus());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));

    verify(mockVerificationService, times(0)).getCountOfRecentCodes(any());
    verify(mockUserService, times(0)).lockRegistrationForUser(any());
    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
    verify(mockUserService, times(0)).saveUnregisteredUser(eq(dto));
    verify(mockPasswordService, times(0)).savePassword(any());
    verify(mockVerificationService, times(0)).generateCode();
    verify(mockVerificationService, times(0)).saveVerificationCode(eq(GENERATED_CODE), any());
    verify(mockEmailService, times(0)).sendVerificationCode(eq(GENERATED_CODE), any());
  }

  @Test
  @DisplayName("initiateRegistration() should throw when registered username exists")
  void initiateRegistrationShouldThrowIfUsernameExists() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    Optional<UserEntity> userEntityOptional =
        Optional.of(
            new UserEntity()
                .setUsername(USERNAME)
                .setEmail(EMAIL)
                .setRole(Role.PLAYER)
                .setRegistered(true));

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(userEntityOptional);

    // Act
    UsernameExistsException thrown =
        assertThrows(
            UsernameExistsException.class, () -> registrationFacade.initiateRegistration(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(
        String.format(
            "Username '%s' already exists. Please choose a different username.", dto.username()),
        thrown.getMessage());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));

    verify(mockVerificationService, times(0)).getCountOfRecentCodes(any());
    verify(mockUserService, times(0)).lockRegistrationForUser(any());
    verify(mockVerificationService, times(0)).invalidateUnexpiredCodes(any());
    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
    verify(mockUserService, times(0)).saveUnregisteredUser(eq(dto));
    verify(mockPasswordService, times(0)).savePassword(any());
    verify(mockVerificationService, times(0)).generateCode();
    verify(mockVerificationService, times(0)).saveVerificationCode(eq(GENERATED_CODE), any());
    verify(mockEmailService, times(0)).sendVerificationCode(eq(GENERATED_CODE), any());
  }

  @Test
  @DisplayName("initiateRegistration() should throw when registered email exists")
  void initiateRegistrationShouldThrowIfEmailExists() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    Optional<UserEntity> userEntityOptional =
        Optional.of(
            new UserEntity()
                .setUsername(DIFFERENT_USERNAME)
                .setEmail(EMAIL)
                .setRole(Role.PLAYER)
                .setRegistered(true));

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(userEntityOptional);

    // Act
    EmailExistsException thrown =
        assertThrows(
            EmailExistsException.class, () -> registrationFacade.initiateRegistration(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(
        String.format(
            "Email address '%s' already exists. Please choose a different email address.", EMAIL),
        thrown.getMessage());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));

    verify(mockVerificationService, times(0)).getCountOfRecentCodes(any());
    verify(mockUserService, times(0)).lockRegistrationForUser(any());
    verify(mockVerificationService, times(0)).invalidateUnexpiredCodes(any());
    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
    verify(mockUserService, times(0)).saveUnregisteredUser(eq(dto));
    verify(mockPasswordService, times(0)).savePassword(any());
    verify(mockVerificationService, times(0)).generateCode();
    verify(mockVerificationService, times(0)).saveVerificationCode(eq(GENERATED_CODE), any());
    verify(mockEmailService, times(0)).sendVerificationCode(eq(GENERATED_CODE), any());
  }

  // completeRegistration()

  @Test
  @DisplayName("compleleteRegistration() should return JWT when successful")
  void completeRegistrationShouldReturnJwtWhenSuccessful() {
    // Arrange
    VerificationCodeDto dto = new VerificationCodeDto(GENERATED_CODE);
    Optional<UserEntity> userEntityOptional =
        Optional.of(
            new UserEntity()
                .setUsername(USERNAME)
                .setEmail(EMAIL)
                .setRole(Role.PLAYER)
                .setRegistered(false));

    when(mockVerificationService.validateCode(dto.verificationCode())).thenReturn(true);
    when(mockVerificationService.getEmailAddressByCode(eq(dto.verificationCode())))
        .thenReturn(EMAIL);
    when(mockUserService.getUserByEmailAddress(eq(EMAIL))).thenReturn(userEntityOptional);

    // Act
    UserJwtDto userJwtDto = registrationFacade.completeRegistration(dto);

    // Assert
    assertNotNull(userJwtDto);

    verify(mockVerificationService).validateCode(eq(dto.verificationCode()));
    verify(mockVerificationService).getEmailAddressByCode(eq(dto.verificationCode()));
    verify(mockUserService).getUserByEmailAddress(eq(EMAIL));
    verify(mockUserService).saveRegisteredUser(eq(userEntityOptional.get()));
    verify(mockVerificationService).invalidateUnexpiredCodes(eq(EMAIL));
    verify(mockTokenService).generateToken(any());
    verify(mockTokenService).getTokenExpirationInstant();
  }

  @Test
  @DisplayName("completeRegistration() should throw when code is valid but no user exists")
  void completeRegistrationShouldThrowWhenValidCodeButNoUser() {
    // Arrange
    VerificationCodeDto dto = new VerificationCodeDto(GENERATED_CODE);
    Optional<UserEntity> userEntityOptional = Optional.empty();

    when(mockVerificationService.validateCode(dto.verificationCode())).thenReturn(true);
    when(mockVerificationService.getEmailAddressByCode(eq(dto.verificationCode())))
        .thenReturn(EMAIL);
    when(mockUserService.getUserByEmailAddress(eq(EMAIL))).thenReturn(userEntityOptional);

    // Act
    InvalidCodeException thrown =
        assertThrows(
            InvalidCodeException.class, () -> registrationFacade.completeRegistration(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(INVALID_CODE_MESSAGE, thrown.getMessage());

    verify(mockVerificationService).validateCode(eq(dto.verificationCode()));
    verify(mockVerificationService).getEmailAddressByCode((eq(dto.verificationCode())));
    verify(mockUserService).getUserByEmailAddress(eq(EMAIL));
    verify(mockVerificationService).invalidateUnexpiredCodes(eq(EMAIL));

    verify(mockUserService, times(0)).saveRegisteredUser(any());
    verify(mockTokenService, times(0)).generateToken(any());
    verify(mockTokenService, times(0)).getTokenExpirationInstant();
  }

  @Test
  @DisplayName("completeRegistration() should throw when code is invalid")
  void compleleteRegistrationShouldThrowWhenInvalidCode() {
    // Arrange
    VerificationCodeDto dto = new VerificationCodeDto(INVALID_CODE);

    when(mockVerificationService.validateCode(dto.verificationCode())).thenReturn(false);

    // Act
    InvalidCodeException thrown =
        assertThrows(
            InvalidCodeException.class, () -> registrationFacade.completeRegistration(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(INVALID_CODE_MESSAGE, thrown.getMessage());

    verify(mockVerificationService).validateCode(eq(dto.verificationCode()));

    verify(mockVerificationService, times(0)).getEmailAddressByCode((eq(dto.verificationCode())));
    verify(mockUserService, times(0)).getUserByEmailAddress(any());
    verify(mockVerificationService, times(0)).invalidateUnexpiredCodes(any());
    verify(mockUserService, times(0)).saveRegisteredUser(any());
    verify(mockTokenService, times(0)).generateToken(any());
    verify(mockTokenService, times(0)).getTokenExpirationInstant();
  }
}
