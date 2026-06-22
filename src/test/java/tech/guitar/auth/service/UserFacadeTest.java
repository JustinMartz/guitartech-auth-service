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

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.repository.PasswordRepository;

@DisplayName("UserFacade")
@ExtendWith(MockitoExtension.class)
public class UserFacadeTest {
  private static final String USERNAME = "gary";
  private static final String DIFFERENT_USERNAME = "megagary";
  private static final String EMAIL = "gary@google.com";
  private static final String PASSWORD = "Megadude#13";

  private static final String GENERATED_CODE = "A1B2C3";
  private static final String VERIFICATION_CODE_SENT_MESSAGE = "Verification code sent via email.";
  private static final String REGISTRATION_LOCKED = "Registration locked.";
  private static final String VERIFICATION_CODE_TOO_MANY_ATTEMPTS =
      "Too many attempts. Please try again in an hour.";
  private static final int MAX_CODES_SENT = 5;

  @Mock private EmailService mockEmailService;
  @Mock private VerificationService mockVerificationService;
  @Mock private UserService mockUserService;
  @Mock private TokenService mockTokenService;
  @Mock private PasswordService mockPasswordService;
  @Mock private PasswordEncoder mockPasswordEncoder;
  @Mock private PasswordRepository mockPasswordRepository;

  @InjectMocks private UserFacade userFacade;

  // initiateRegistration()

  @Test
  @DisplayName("initiateRegistration() should initiate when valid DTO and no existing user")
  void initiateRegistrationShouldInitiateWhenValidDto() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    User savedUnregisteredUser =
        User.builder()
            .email(dto.email())
            .isRegistered(false)
            .username(dto.username())
            .id(1L)
            .build();
    User nullUser = null;
    GuitarTechApiMessage apiMessage =
        new GuitarTechApiMessage(VERIFICATION_CODE_SENT_MESSAGE, HttpStatus.OK);

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(nullUser);
    when(mockUserService.saveUnregisteredUser(any(User.class))).thenReturn(savedUnregisteredUser);
    when(mockVerificationService.generateCode()).thenReturn(GENERATED_CODE);
    when(mockEmailService.sendVerificationCode(
            eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail())))
        .thenReturn(apiMessage);

    // Act
    GuitarTechApiMessage returnedApiMessage = userFacade.initiateRegistration(dto);

    // Assert
    assertNotNull(returnedApiMessage);
    assertEquals(HttpStatus.OK.value(), returnedApiMessage.getHttpStatus());
    assertEquals(VERIFICATION_CODE_SENT_MESSAGE, returnedApiMessage.getMessage());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));
    verify(mockUserService).saveUnregisteredUser(any(User.class));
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
    User savedUnregisteredUser =
        User.builder()
            .email(dto.email())
            .isRegistered(false)
            .username(dto.username())
            .id(1L)
            .build();
    GuitarTechApiMessage apiMessage =
        new GuitarTechApiMessage(VERIFICATION_CODE_SENT_MESSAGE, HttpStatus.OK);

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(savedUnregisteredUser);
    when(mockVerificationService.generateCode()).thenReturn(GENERATED_CODE);
    when(mockEmailService.sendVerificationCode(
            eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail())))
        .thenReturn(apiMessage);
    when(mockVerificationService.getCountOfRecentCodes(eq(savedUnregisteredUser.getEmail())))
        .thenReturn(1);

    // Act
    GuitarTechApiMessage returnedApiMessage = userFacade.initiateRegistration(dto);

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
    verify(mockUserService, times(0)).saveUnregisteredUser(any(User.class));
    verify(mockUserService, times(0)).lockRegistrationForUser(any());
    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
  }

  @Test
  @DisplayName("initiateRegistration() should lock User when max attempts reached")
  void initiateRegistrationShouldLockUserWhenMaxAttempts() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    User savedUnregisteredUser =
        User.builder()
            .email(dto.email())
            .isRegistered(false)
            .username(dto.username())
            .id(1L)
            .build();

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(savedUnregisteredUser);
    when(mockVerificationService.getCountOfRecentCodes(eq(savedUnregisteredUser.getEmail())))
        .thenReturn(MAX_CODES_SENT);

    // Act
    GuitarTechApiMessage returnedApiMessage = userFacade.initiateRegistration(dto);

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
    verify(mockUserService, times(0)).saveUnregisteredUser(any(User.class));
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
    User user =
        User.builder()
            .username(dto.username())
            .email(dto.email())
            .registrationLockedOn(Instant.now())
            .build();

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(user);

    // Act
    GuitarTechApiMessage returnedApiMessage = userFacade.initiateRegistration(dto);

    // Assert
    assertNotNull(returnedApiMessage);
    assertEquals(REGISTRATION_LOCKED, returnedApiMessage.getMessage());
    assertEquals(HttpStatus.LOCKED.value(), returnedApiMessage.getHttpStatus());

    verify(mockUserService).getUserByEmailAddress(eq(dto.email()));

    verify(mockVerificationService, times(0)).getCountOfRecentCodes(any());
    verify(mockUserService, times(0)).lockRegistrationForUser(any());
    verify(mockUserService, times(0)).deleteUser(any());
    verify(mockPasswordService, times(0)).deletePasswordByUser(any());
    verify(mockUserService, times(0)).saveUnregisteredUser(any(User.class));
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
    User user = User.builder().username(USERNAME).email(EMAIL).isRegistered(true).build();

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(user);

    // Act
    UsernameExistsException thrown =
        assertThrows(UsernameExistsException.class, () -> userFacade.initiateRegistration(dto));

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
    verify(mockUserService, times(0)).saveUnregisteredUser(any(User.class));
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
    User user = User.builder().username(DIFFERENT_USERNAME).email(EMAIL).isRegistered(true).build();

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(user);

    // Act
    EmailExistsException thrown =
        assertThrows(EmailExistsException.class, () -> userFacade.initiateRegistration(dto));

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
    verify(mockUserService, times(0)).saveUnregisteredUser(any(User.class));
    verify(mockPasswordService, times(0)).savePassword(any());
    verify(mockVerificationService, times(0)).generateCode();
    verify(mockVerificationService, times(0)).saveVerificationCode(eq(GENERATED_CODE), any());
    verify(mockEmailService, times(0)).sendVerificationCode(eq(GENERATED_CODE), any());
  }

  @Test
  void initiateRegistration_shouldDelete_existingUser_whenNoRecentCodes() {
    // Arrange
    int countOfRecentCodes = 0;
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    User savedUnregisteredUser =
        User.builder()
            .email(dto.email())
            .isRegistered(false)
            .username(dto.username())
            .id(1L)
            .build();
    GuitarTechApiMessage apiMessage =
        new GuitarTechApiMessage(VERIFICATION_CODE_SENT_MESSAGE, HttpStatus.OK);

    when(mockUserService.getUserByEmailAddress(eq(dto.email()))).thenReturn(savedUnregisteredUser);
    when(mockVerificationService.getCountOfRecentCodes(any(String.class)))
        .thenReturn(countOfRecentCodes);
    when(mockVerificationService.generateCode()).thenReturn(GENERATED_CODE);
    when(mockEmailService.sendVerificationCode(
            eq(GENERATED_CODE), eq(savedUnregisteredUser.getEmail())))
        .thenReturn(apiMessage);

    // Act
    GuitarTechApiMessage returnedApiMessage = userFacade.initiateRegistration(dto);

    // Assert
    assertNotNull(returnedApiMessage);

    verify(mockUserService).deleteUser(eq(savedUnregisteredUser));
    verify(mockPasswordService).deletePasswordByUser(eq(savedUnregisteredUser));
    verify(mockUserService).saveUnregisteredUser(any(User.class));
    verify(mockPasswordService).savePassword(any(Password.class));
  }
}
