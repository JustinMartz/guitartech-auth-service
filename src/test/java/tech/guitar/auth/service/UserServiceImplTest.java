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

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import tech.guitar.auth.AbstractIntegrationTest;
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
import tech.guitar.auth.repository.PasswordRepository;
import tech.guitar.auth.repository.UserRepository;
import tech.guitar.auth.testutil.UserEntityBuilder;

@DisplayName("UserServiceImplTest")
@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest extends AbstractIntegrationTest {
  @Mock private UserRepository mockUserRepository;

  @Mock private PasswordRepository mockPasswordRepository;

  @Mock private PasswordEncoder mockPasswordEncoder;

  @InjectMocks private UserServiceImpl userService;

  private static final String USERNAME_EXISTS_EXCEPTION_MESSAGE =
      "Username 'gary' already exists. Please choose a different username.";
  private static final String EMAIL_EXISTS_EXCEPTION_MESSAGE =
      "Email address 'gary@google.com' already exists. Please choose a different email address.";
  private static final String EMAIL_IN_DB_EXISTS_EXCEPTION_MESSAGE =
      "Email address 'arcturus@google.com' already exists. Please choose a different email"
          + " address.";
  private static final String INVALID_LOGIN_EXCEPTION_MESSAGE =
      "Invalid username or password. Please try again.";
  private static final String USER_NOT_FOUND_EXCEPTION_MESSAGE = "User not found.";
  private static final String INVALID_PASSWORD_EXCEPTION_MESSAGE = "Invalid password.";

  private static final Long USER_ID = 2L;
  private static final String DTO_PASSWORD = "asdf";
  private static final String WRONG_PASSWORD = "wwww";
  private static final String PASSWORD_HASH = "jkl;";
  private static final String USERNAME = "gary";
  private static final String NEW_USERNAME = "arcturus_mengsk";
  private static final UUID EXTERNAL_ID = UUID.randomUUID();
  private static final String EMAIL = "gary@google.com";
  private static final String NEW_EMAIL = "arcturus@google.com";

  // registerUser()
  @Test
  @DisplayName("registerUser() should register a new user without a password")
  public void registerUserShouldRegisterUserWithoutPassword() {
    // Arrange
    RegistrationDto dto = new RegistrationDto("gary", "gary@google.com");
    UserEntity userEntity =
        UserEntityBuilder.aUser()
            .withUsername(dto.username())
            .withEmail(dto.email())
            .withId(1L)
            .build();
    when(mockUserRepository.save(any())).thenReturn(userEntity);

    // Act
    User user = userService.registerUser(dto);

    // Assert
    assertNotNull(user);
    assertEquals(dto.username(), user.getUsername());
    assertEquals(dto.email(), user.getEmail());
    assertEquals(Role.PLAYER, user.getRole());
    assertNotNull(user.getExternalId());
    assertNotNull(user.getId());

    verify(mockUserRepository).existsByUsername(dto.username());
    verify(mockUserRepository).existsByEmail(dto.email());
    verify(mockUserRepository).save(any());
    verify(mockPasswordRepository, times(0)).save(any());
  }

  @Test
  @DisplayName("registerUser() should register a new user with a password")
  public void registerUserShouldRegisterUserWithPassword() {
    // Arrange
    RegistrationDto dto = new RegistrationDto("gary", "password", "gary@google.com");
    UserEntity userEntity =
        UserEntityBuilder.aUser()
            .withUsername(dto.username())
            .withEmail(dto.email())
            .withId(1L)
            .build();
    when(mockUserRepository.save(any())).thenReturn(userEntity);
    when(mockPasswordEncoder.encode(dto.password())).thenReturn("sdf");

    // Act
    User user = userService.registerUser(dto);

    // Assert
    assertNotNull(user);
    assertEquals(dto.username(), user.getUsername());
    assertEquals(dto.email(), user.getEmail());
    assertEquals(Role.PLAYER, user.getRole());
    assertNotNull(user.getExternalId());
    assertNotNull(user.getId());

    verify(mockUserRepository).existsByUsername(dto.username());
    verify(mockUserRepository).existsByEmail(dto.email());
    verify(mockUserRepository).save(any());
    verify(mockPasswordRepository).save(any());
    verify(mockPasswordEncoder).encode(any());
  }

  @Test
  @DisplayName("registerUser() should throw exception when username already exists")
  void registerUserShouldThrowWhenDuplicateUsernameExists() {
    // Arrange
    RegistrationDto dto = new RegistrationDto("gary", "gary@google.com");
    when(mockUserRepository.existsByUsername(dto.username())).thenReturn(true);

    // Act
    UsernameExistsException thrown =
        assertThrows(UsernameExistsException.class, () -> userService.registerUser(dto));

    // Assert
    assertEquals(USERNAME_EXISTS_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository, times(0)).save(any());
    verify(mockPasswordRepository, times(0)).save(any());
    verify(mockPasswordEncoder, times(0)).encode(any());
  }

  @Test
  @DisplayName("registerUser() should throw exception when email already exists")
  void registerUserShouldThrowWhenDuplicateEmailExists() {
    // Arrange
    RegistrationDto dto = new RegistrationDto("gary", "gary@google.com");
    when(mockUserRepository.existsByEmail(dto.email())).thenReturn(true);

    // Act
    EmailExistsException thrown =
        assertThrows(EmailExistsException.class, () -> userService.registerUser(dto));

    // Assert
    assertEquals(EMAIL_EXISTS_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository, times(0)).save(any());
    verify(mockPasswordRepository, times(0)).save(any());
    verify(mockPasswordEncoder, times(0)).encode(any());
  }

  // login()
  @Test
  @DisplayName("login() should return user when given valid login DTO")
  void loginShouldReturnUserGivenValidDto() {
    // Arrange
    LoginDto dto = new LoginDto(USERNAME, DTO_PASSWORD);
    UserEntity userEntity =
        new UserEntity().setUsername(USERNAME).setId(USER_ID).setRole(Role.PLAYER);
    Optional<UserEntity> userOptional = Optional.of(userEntity);
    PasswordEntity passwordEntity = new PasswordEntity().setPasswordHash(PASSWORD_HASH);
    Optional<PasswordEntity> passwordOptional = Optional.of(passwordEntity);

    when(mockUserRepository.findByUsername(eq(dto.username()))).thenReturn(userOptional);
    when(mockPasswordRepository.findByUserId(eq(userEntity.getId()))).thenReturn(passwordOptional);
    when(mockPasswordEncoder.encode(eq(passwordEntity.getPasswordHash())))
        .thenReturn(PASSWORD_HASH);
    when(mockPasswordEncoder.matches(eq(dto.password()), eq(passwordEntity.getPasswordHash())))
        .thenReturn(true);

    // Act
    User user = userService.login(dto);

    // Assert
    assertNotNull(user);
    assertEquals(USERNAME, user.getUsername());
    assertEquals(USER_ID, user.getId());

    verify(mockUserRepository).findByUsername(eq(dto.username()));
    verify(mockPasswordRepository).findByUserId(user.getId());
    verify(mockPasswordEncoder)
        .matches(eq(dto.password()), eq(passwordOptional.get().getPasswordHash()));
  }

  @Test
  @DisplayName("login() should throw exception when username not found")
  void loginShouldThrowWhenNoUserIsFound() {
    // Arrange
    LoginDto dto = new LoginDto(USERNAME, DTO_PASSWORD);
    Optional<UserEntity> userOptional = Optional.empty();
    when(mockUserRepository.findByUsername(eq(dto.username()))).thenReturn(userOptional);

    // Act
    InvalidLoginException thrown =
        assertThrows(InvalidLoginException.class, () -> userService.login(dto));

    // Assert
    assertEquals(INVALID_LOGIN_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository).findByUsername(eq(dto.username()));
    verify(mockPasswordRepository, times(0)).findByUserId(any());
    verify(mockPasswordEncoder, times(0)).matches(any(), any());
  }

  @Test
  @DisplayName("login() should throw exception when passwords don't match")
  void loginShouldThrowWhenPasswordsAreNotMatched() {
    // Arrange
    LoginDto dto = new LoginDto(USERNAME, DTO_PASSWORD);
    UserEntity userEntity =
        new UserEntity().setUsername(USERNAME).setId(USER_ID).setRole(Role.PLAYER);
    Optional<UserEntity> userOptional = Optional.of(userEntity);
    Optional<PasswordEntity> passwordOptional =
        Optional.of(new PasswordEntity().setPasswordHash(PASSWORD_HASH));

    when(mockUserRepository.findByUsername(eq(dto.username()))).thenReturn(userOptional);
    when(mockPasswordRepository.findByUserId(eq(userEntity.getId()))).thenReturn(passwordOptional);
    when(mockPasswordEncoder.encode(eq(passwordOptional.get().getPasswordHash())))
        .thenReturn(PASSWORD_HASH);
    when(mockPasswordEncoder.matches(
            eq(dto.password()), eq(passwordOptional.get().getPasswordHash())))
        .thenReturn(false);

    // Act
    InvalidLoginException thrown =
        assertThrows(InvalidLoginException.class, () -> userService.login(dto));

    // Assert
    assertEquals(INVALID_LOGIN_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository).findByUsername(eq(dto.username()));
    verify(mockPasswordRepository).findByUserId(eq(userEntity.getId()));
    verify(mockPasswordEncoder).matches(dto.password(), passwordOptional.get().getPasswordHash());
  }

  // updateUser()
  @Test
  @DisplayName("updateUser() should throw exception when no user found")
  void updateUserShouldThrowWhenUserNotFound() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(USERNAME, EMAIL);

    when(mockUserRepository.findByExternalId(EXTERNAL_ID)).thenReturn(Optional.empty());

    // Act
    UserNotFoundException thrown =
        assertThrows(UserNotFoundException.class, () -> userService.updateUser(EXTERNAL_ID, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(USER_NOT_FOUND_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository, times(0)).existsByUsername(dto.username());
    verify(mockUserRepository, times(0)).existsByEmail(any());
    verify(mockUserRepository, times(0)).save(any());
  }

  @Test
  @DisplayName("updateUser() should throw when username exists")
  void updateUserShouldThrowWhenUsernameExists() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(USERNAME, EMAIL);
    Optional<UserEntity> userOptional =
        Optional.of(new UserEntity().setUsername("arcturus_mengsk"));

    when(mockUserRepository.findByExternalId(EXTERNAL_ID)).thenReturn(userOptional);
    when(mockUserRepository.existsByUsername(eq(dto.username()))).thenReturn(true);

    // Act
    UsernameExistsException thrown =
        assertThrows(UsernameExistsException.class, () -> userService.updateUser(EXTERNAL_ID, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(USERNAME_EXISTS_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository).existsByUsername(eq(dto.username()));
    verify(mockUserRepository, times(0)).existsByEmail(dto.email());
    verify(mockUserRepository, times(0)).save(any());
  }

  @Test
  @DisplayName("updateUser() should save user with existing username")
  void updateUserShouldSaveUserWithSameUsername() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(USERNAME, EMAIL);
    Optional<UserEntity> userOptional =
        Optional.of(new UserEntity().setUsername(USERNAME).setId(USER_ID).setRole(Role.PLAYER));

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockUserRepository.save(eq(userOptional.get()))).thenReturn(userOptional.get());

    // Act
    User user = userService.updateUser(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(USERNAME, user.getUsername());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository, times(0)).existsByUsername(eq(dto.username()));
    verify(mockUserRepository).save(eq(userOptional.get()));
  }

  @Test
  @DisplayName("updateUser() should save user with new username")
  void updateUserShouldSaveUserWithNewUsername() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(NEW_USERNAME, EMAIL);
    UserEntity existingUserEntity = new UserEntity().setUsername(USERNAME).setId(USER_ID);
    Optional<UserEntity> userOptional = Optional.of(existingUserEntity);
    UserEntity updatedUserEntity =
        new UserEntity()
            .setUsername(dto.username())
            .setId(USER_ID)
            .setRole(Role.PLAYER)
            .setEmail(EMAIL);

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockUserRepository.save(any())).thenReturn(updatedUserEntity);

    // Act
    User user = userService.updateUser(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(NEW_USERNAME, user.getUsername());
    assertEquals(EMAIL, user.getEmail());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository).existsByUsername(eq(dto.username()));
    verify(mockUserRepository).save(eq(userOptional.get()));
  }

  @Test
  @DisplayName("updateUser() should save user with null username and new email")
  void updateUserShouldSaveUserWithNullUsernameAndNewEmail() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(null, NEW_EMAIL);
    UserEntity existingUserEntity =
        new UserEntity().setUsername(USERNAME).setId(USER_ID).setEmail(EMAIL);
    Optional<UserEntity> userOptional = Optional.of(existingUserEntity);
    UserEntity updatedUserEntity =
        new UserEntity()
            .setUsername(dto.username())
            .setId(USER_ID)
            .setRole(Role.PLAYER)
            .setEmail(NEW_EMAIL);

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockUserRepository.save(any())).thenReturn(updatedUserEntity);

    // Act
    User user = userService.updateUser(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(dto.email(), user.getEmail());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository, times(0)).existsByUsername(eq(dto.username()));
    verify(mockUserRepository).existsByEmail(dto.email());
    verify(mockUserRepository).save(eq(userOptional.get()));
  }

  @Test
  @DisplayName("updateUser() should throw exception when DTO email already exists")
  void updateUserShouldThrowWhenEmailExists() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(USERNAME, NEW_EMAIL);
    Optional<UserEntity> userOptional =
        Optional.of(
            new UserEntity()
                .setId(USER_ID)
                .setEmail(EMAIL)
                .setUsername(USERNAME)
                .setRole(Role.PLAYER));

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockUserRepository.existsByEmail(eq(dto.email()))).thenReturn(true);

    // Act
    EmailExistsException thrown =
        assertThrows(EmailExistsException.class, () -> userService.updateUser(EXTERNAL_ID, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(EMAIL_IN_DB_EXISTS_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository, times(0)).existsByUsername(dto.username());
    verify(mockUserRepository).existsByEmail(eq(dto.email()));
    verify(mockUserRepository, times(0)).save(any());
  }

  @Test
  @DisplayName("updateUser() should skip setting email for userEntity when email is null")
  void updateUserShouldSkipSettingEmailWhenNull() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(USERNAME, null);
    Optional<UserEntity> userOptional =
        Optional.of(
            new UserEntity()
                .setId(USER_ID)
                .setEmail(EMAIL)
                .setUsername(USERNAME)
                .setRole(Role.PLAYER));

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockUserRepository.save(any())).thenReturn(userOptional.get());

    // Act
    User user = userService.updateUser(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(userOptional.get().getEmail(), user.getEmail());

    verify(mockUserRepository, times(0)).existsByEmail(dto.email());
    verify(mockUserRepository).save(any());
  }

  @Test
  @DisplayName("updateUser() should skip setting email for userEntity when emails are same")
  void updateUserShouldSkipSettingEmailsAreSame() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(USERNAME, EMAIL);
    Optional<UserEntity> userOptional =
        Optional.of(
            new UserEntity()
                .setId(USER_ID)
                .setEmail(EMAIL)
                .setUsername(USERNAME)
                .setRole(Role.PLAYER));

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockUserRepository.save(any())).thenReturn(userOptional.get());

    // Act
    User user = userService.updateUser(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(userOptional.get().getEmail(), user.getEmail());

    verify(mockUserRepository, times(0)).existsByEmail(dto.email());
    verify(mockUserRepository).save(any());
  }

  @Test
  @DisplayName("updateUser() should not change role in DB if DTO role is null")
  void updateUserShouldNotChangeRoleIfNull() {
    // Arrange
    UpdateUserDto dto = new UpdateUserDto(USERNAME, EMAIL);
    Optional<UserEntity> userOptional =
        Optional.of(
            new UserEntity()
                .setId(USER_ID)
                .setEmail(EMAIL)
                .setUsername(USERNAME)
                .setRole(Role.PLAYER));

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockUserRepository.save(any())).thenReturn(userOptional.get());

    // Act
    User user = userService.updateUser(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(userOptional.get().getRole(), user.getRole().getValue());

    verify(mockUserRepository, times(0)).existsByUsername(dto.username());
    verify(mockUserRepository, times(0)).existsByEmail(dto.email());
    verify(mockUserRepository).save(any());
  }

  // updateRole()
  @Test
  @DisplayName("updateRole() should throw if no user")
  void updateRoleShouldThrowIfNoUser() {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.getValue());

    // Act
    UserNotFoundException thrown =
        assertThrows(UserNotFoundException.class, () -> userService.updateRole(EXTERNAL_ID, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(USER_NOT_FOUND_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository, times(0)).save(any());
  }

  @Test
  @DisplayName("updateRole() should not save if same role")
  void updateRoleShouldNotSaveIfSameRole() {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.getValue());
    Optional<UserEntity> userOptional =
        Optional.of(
            new UserEntity()
                .setId(USER_ID)
                .setRole(Role.ADMIN)
                .setUsername(USERNAME)
                .setEmail(EMAIL));

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);

    // Act
    User user = userService.updateRole(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(userOptional.get().getRole(), user.getRole().getValue());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository, times(0)).save(eq(userOptional.get()));
  }

  @Test
  @DisplayName("updateRole() should save if different role")
  void updateRoleShouldSaveIfDifferentRole() {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(Role.PLAYER.getValue());
    Optional<UserEntity> userOptional =
        Optional.of(
            new UserEntity()
                .setId(USER_ID)
                .setRole(Role.ADMIN)
                .setUsername(USERNAME)
                .setEmail(EMAIL));
    Role originalUserRole = Role.fromString(userOptional.get().getRole());

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);

    // Act
    User user = userService.updateRole(EXTERNAL_ID, dto);

    // Assert
    assertNotNull(user);
    assertEquals(dto.role(), user.getRole().getValue());
    assertNotEquals(userOptional.get().getRole(), originalUserRole);

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockUserRepository).save(eq(userOptional.get()));
  }

  @Test
  @DisplayName("updatePassword() should save if valid user and new password")
  void updatePasswordShouldSaveIfValidUser() {
    // Arrange
    PasswordDto dto = new PasswordDto(DTO_PASSWORD);
    UserEntity userEntity =
        new UserEntity().setId(USER_ID).setRole(Role.PLAYER).setUsername(USERNAME).setEmail(EMAIL);
    Optional<UserEntity> userOptional = Optional.of(userEntity);
    PasswordEntity passwordEntity =
        new PasswordEntity().setId(1L).setPasswordHash(PASSWORD_HASH).setUser(userEntity);
    Optional<PasswordEntity> passwordOptional = Optional.of(passwordEntity);

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockPasswordRepository.findByUserId(eq(USER_ID))).thenReturn(passwordOptional);
    when(mockPasswordEncoder.encode(eq(dto.password()))).thenReturn(PASSWORD_HASH);

    // Act
    userService.updatePassword(EXTERNAL_ID, dto);

    // Assert
    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockPasswordRepository).findByUserId(eq(userEntity.getId()));
    verify(mockPasswordEncoder).matches(eq(dto.password()), eq(passwordEntity.getPasswordHash()));
    verify(mockPasswordEncoder).encode(eq(dto.password()));
    verify(mockPasswordRepository).save(any());
  }

  @Test
  @DisplayName("updatePassword() should throw if invalid user")
  void updatePasswordShouldThrowIfInvalidUser() {
    // Arrange
    PasswordDto dto = new PasswordDto(DTO_PASSWORD);

    // Act
    UserNotFoundException thrown =
        assertThrows(
            UserNotFoundException.class, () -> userService.updatePassword(EXTERNAL_ID, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(USER_NOT_FOUND_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockPasswordEncoder, times(0)).encode(eq(dto.password()));
    verify(mockPasswordRepository, times(0)).save(any());
  }

  @Test
  @DisplayName("updatePassword() should throw if same password")
  void updatePasswordShouldThrowIfSamePassword() {
    // Arrange
    PasswordDto dto = new PasswordDto(DTO_PASSWORD);
    UserEntity userEntity =
        new UserEntity().setId(USER_ID).setRole(Role.PLAYER).setUsername(USERNAME).setEmail(EMAIL);
    Optional<UserEntity> userOptional = Optional.of(userEntity);
    PasswordEntity passwordEntity =
        new PasswordEntity().setId(1L).setPasswordHash(PASSWORD_HASH).setUser(userEntity);
    Optional<PasswordEntity> passwordOptional = Optional.of(passwordEntity);

    when(mockUserRepository.findByExternalId(eq(EXTERNAL_ID))).thenReturn(userOptional);
    when(mockPasswordRepository.findByUserId(eq(userEntity.getId()))).thenReturn(passwordOptional);
    when(mockPasswordEncoder.matches(eq(dto.password()), eq(passwordEntity.getPasswordHash())))
        .thenReturn(true);

    // Act
    InvalidPasswordException thrown =
        assertThrows(
            InvalidPasswordException.class, () -> userService.updatePassword(EXTERNAL_ID, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(INVALID_PASSWORD_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository).findByExternalId(eq(EXTERNAL_ID));
    verify(mockPasswordRepository).findByUserId(eq(userEntity.getId()));
    verify(mockPasswordEncoder).matches(eq(dto.password()), eq(passwordEntity.getPasswordHash()));
    verify(mockPasswordEncoder, times(0)).encode(eq(dto.password()));
    verify(mockPasswordRepository, times(0)).save(any());
  }
}
