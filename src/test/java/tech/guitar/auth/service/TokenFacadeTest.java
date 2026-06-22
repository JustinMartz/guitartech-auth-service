package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.HashSet;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.guitar.auth.domain.Role;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.domain.VerificationCode;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.dto.VerificationCodeDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.InvalidCodeException;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.mapper.UserMapper;

@DisplayName("TokenFacade")
@ExtendWith(MockitoExtension.class)
public class TokenFacadeTest {
  private static Long USER_ID = 1L;
  private static String USERNAME = "reginaldo";
  private static String EMAIL = "reggie@microsoft.com";
  private static String PASSWORD = "Thisisatestpassword123!@#";
  private static String MOCK_TOKEN = "eyMOCKTOKEN";
  private static String INVALID_USERNAME = "notauser";
  private static String INVALID_PASSWORD = "nottherightpassword123!@#";
  private static final String EXCEPTION_MESSAGE = "Invalid username or password. Please try again.";
  private static final String GENERATED_CODE = "A1B2C3";
  private static final String INVALID_CODE = "D4E5F6";
  private static final String INVALID_CODE_MESSAGE =
      "That verification code is invalid. Please try again.";

  @Mock private UserService mockUserService;
  @Mock private TokenService mockTokenService;
  @Mock private PasswordService mockPasswordService;
  @Mock private VerificationService mockVerificationService;
  @Mock private RoleService mockRoleService;

  @InjectMocks private TokenFacade tokenFacade;

  @Test
  @DisplayName("login() should return UserJwtDto when given valid DTO")
  void loginShouldReturnUserJwtDtoWhenSuccessful() {
    // Arrange
    LoginDto dto = new LoginDto(USERNAME, PASSWORD);
    UserEntity userEntity =
        new UserEntity()
            .setId(USER_ID)
            .setUsername(USERNAME)
            .setEmail(EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRegistered(true);
    User user = UserMapper.toDomain(userEntity);

    when(mockUserService.getUserByUsername(eq(dto.username()))).thenReturn(user);
    when(mockPasswordService.checkPasswordMatchesDto(eq(user.getExternalId()), eq(dto.password())))
        .thenReturn(true);
    when(mockTokenService.generateToken(eq(user))).thenReturn(MOCK_TOKEN);
    when(mockTokenService.getTokenExpirationInstant()).thenReturn(Instant.now());

    // Act
    UserJwtDto returnedUserJwtDto = tokenFacade.login(dto);

    // Assert
    assertNotNull(returnedUserJwtDto);
    assertEquals(userEntity.getExternalId(), returnedUserJwtDto.id());
    assertEquals(USERNAME, returnedUserJwtDto.username());
    assertEquals(MOCK_TOKEN, returnedUserJwtDto.token());
    assertTrue(returnedUserJwtDto.tokenExpiresAt().isBefore(Instant.now()));

    verify(mockUserService).getUserByUsername(eq(dto.username()));
    verify(mockPasswordService)
        .checkPasswordMatchesDto(eq(user.getExternalId()), eq(dto.password()));
    verify(mockTokenService).generateToken(eq(user));
    verify(mockTokenService).getTokenExpirationInstant();
  }

  @Test
  @DisplayName("login() should throw exception when User not found")
  void loginShouldThrowWhenUserNotFound() {
    // Arrange
    LoginDto dto = new LoginDto(INVALID_USERNAME, PASSWORD);

    when(mockUserService.getUserByUsername(eq(dto.username()))).thenReturn(null);

    // Act
    InvalidLoginException thrown =
        assertThrows(InvalidLoginException.class, () -> tokenFacade.login(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserService).getUserByUsername((eq(dto.username())));
    verify(mockPasswordService, times(0)).checkPasswordMatchesDto(any(), eq(dto.password()));
    verify(mockTokenService, times(0)).generateToken(any());
    verify(mockTokenService, times(0)).getTokenExpirationInstant();
  }

  @Test
  @DisplayName("login() should throw when passed deleted User")
  void loginShouldThrowWhenDeletedUser() {
    // Arrange
    LoginDto dto = new LoginDto(USERNAME, PASSWORD);
    User deletedUser =
        User.builder()
            .id(USER_ID)
            .deletedAt(Instant.now())
            .email(EMAIL)
            .username(USERNAME)
            .externalId(UUID.randomUUID())
            .build();

    when(mockUserService.getUserByUsername(eq(dto.username()))).thenReturn(deletedUser);

    // Act
    InvalidLoginException thrown =
        assertThrows(InvalidLoginException.class, () -> tokenFacade.login(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserService).getUserByUsername((eq(dto.username())));
    verify(mockPasswordService, times(0)).checkPasswordMatchesDto(any(), eq(dto.password()));
    verify(mockTokenService, times(0)).generateToken(any());
    verify(mockTokenService, times(0)).getTokenExpirationInstant();
  }

  @Test
  @DisplayName("login() should throw exception when passed invalid password")
  void loginShouldThrowWhenInvalidPassword() {
    // Arrange
    LoginDto dto = new LoginDto(USERNAME, INVALID_PASSWORD);
    UserEntity userEntity =
        new UserEntity()
            .setId(USER_ID)
            .setUsername(USERNAME)
            .setEmail(EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRegistered(true);
    User user = UserMapper.toDomain(userEntity);

    when(mockUserService.getUserByUsername(eq(dto.username()))).thenReturn(user);
    when(mockPasswordService.checkPasswordMatchesDto(eq(user.getExternalId()), eq(dto.password())))
        .thenReturn(false);

    // Act
    InvalidLoginException thrown =
        assertThrows(InvalidLoginException.class, () -> tokenFacade.login(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserService).getUserByUsername((eq(dto.username())));
    verify(mockPasswordService).checkPasswordMatchesDto(any(), eq(dto.password()));
    verify(mockTokenService, times(0)).generateToken(any());
    verify(mockTokenService, times(0)).getTokenExpirationInstant();
  }

  // completeRegistration()

  @Test
  @DisplayName("compleleteRegistration() should return JWT when successful")
  void completeRegistrationShouldReturnJwtWhenSuccessful() {
    // Arrange
    VerificationCodeDto dto = new VerificationCodeDto(GENERATED_CODE);
    VerificationCode verificationCode = new VerificationCode(dto.verificationCode());
    User user =
        User.builder()
            .id(1L)
            .username(USERNAME)
            .email(EMAIL)
            .isRegistered(false)
            .externalId(UUID.randomUUID())
            .build();
    User savedRegisteredUser =
        User.builder()
            .id(1L)
            .username(USERNAME)
            .email(EMAIL)
            .isRegistered(true)
            .externalId(user.getExternalId())
            .build();
    Role role = new Role(1L, "PLAYER", "GuitarTech Player", new HashSet<>());
    when(mockVerificationService.validateCode(verificationCode)).thenReturn(true);
    when(mockVerificationService.getEmailAddressByCode(verificationCode)).thenReturn(EMAIL);
    when(mockUserService.getUserByEmailAddress(eq(EMAIL))).thenReturn(user);
    when(mockUserService.saveRegisteredUser(any(User.class))).thenReturn(savedRegisteredUser);
    when(mockRoleService.getRoleByName(eq(role.getName()))).thenReturn(role);

    // Act
    UserJwtDto userJwtDto = tokenFacade.completeRegistration(dto);

    // Assert
    assertNotNull(userJwtDto);

    verify(mockVerificationService).validateCode(eq(verificationCode));
    verify(mockVerificationService).getEmailAddressByCode(eq(verificationCode));
    verify(mockUserService).getUserByEmailAddress(eq(EMAIL));
    verify(mockUserService).saveRegisteredUser(any(User.class));
    verify(mockVerificationService).invalidateUnexpiredCodes(eq(EMAIL));
    verify(mockTokenService).generateToken(any());
    verify(mockTokenService).getTokenExpirationInstant();
    verify(mockRoleService).getRoleByName(eq(role.getName()));
  }

  @Test
  @DisplayName("completeRegistration() should throw when code is valid but no user exists")
  void completeRegistrationShouldThrowWhenValidCodeButNoUser() {
    // Arrange
    VerificationCodeDto dto = new VerificationCodeDto(GENERATED_CODE);
    VerificationCode verificationCode = new VerificationCode(dto.verificationCode());
    User nullUser = null;

    when(mockVerificationService.validateCode(eq(verificationCode))).thenReturn(true);
    when(mockVerificationService.getEmailAddressByCode(eq(verificationCode))).thenReturn(EMAIL);
    when(mockUserService.getUserByEmailAddress(eq(EMAIL))).thenReturn(nullUser);

    // Act
    InvalidCodeException thrown =
        assertThrows(InvalidCodeException.class, () -> tokenFacade.completeRegistration(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(INVALID_CODE_MESSAGE, thrown.getMessage());

    verify(mockVerificationService).validateCode(eq(verificationCode));
    verify(mockVerificationService).getEmailAddressByCode((eq(verificationCode)));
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
    VerificationCode verificationCode = new VerificationCode(dto.verificationCode());

    when(mockVerificationService.validateCode(verificationCode)).thenReturn(false);

    // Act
    InvalidCodeException thrown =
        assertThrows(InvalidCodeException.class, () -> tokenFacade.completeRegistration(dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(INVALID_CODE_MESSAGE, thrown.getMessage());

    verify(mockVerificationService).validateCode(eq(verificationCode));

    verify(mockVerificationService, times(0)).getEmailAddressByCode((eq(verificationCode)));
    verify(mockUserService, times(0)).getUserByEmailAddress(any());
    verify(mockVerificationService, times(0)).invalidateUnexpiredCodes(any());
    verify(mockUserService, times(0)).saveRegisteredUser(any());
    verify(mockTokenService, times(0)).generateToken(any());
    verify(mockTokenService, times(0)).getTokenExpirationInstant();
  }
}
