package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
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
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.exception.EmailExistsException;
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

  private static final Long USER_ID = 2L;
  private static final String DTO_PASSWORD = "asdf";
  private static final String PASSWORD_HASH = "jkl;";
  private static final String USERNAME = "gary";

  @Test
  @DisplayName("should register a new user without a password")
  void shouldRegisterUserWithoutPassword() {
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
  @DisplayName("should register a new user with a password")
  void shouldRegisterUserWithPassword() {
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
  @DisplayName("should throw exception when username already exists")
  void shouldThrowWhenDuplicateUsernameExists() {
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
  @DisplayName("should throw exception when email already exists")
  void shouldThrowWhenDuplicateEmailExists() {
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

  @Test
  @DisplayName("should return user when given valid login DTO")
  void givenValidDtoWhenLoginThenUserReturned() {
    // Arrange
    LoginDto dto = new LoginDto(USERNAME, DTO_PASSWORD);
    UserEntity userEntity =
        new UserEntity().setUsername(USERNAME).setId(USER_ID).setRole(Role.PLAYER);
    Optional<UserEntity> userOptional = Optional.of(userEntity);
    PasswordEntity passwordEntity = new PasswordEntity().setPasswordHash(PASSWORD_HASH);

    when(mockUserRepository.findByUsername(eq(dto.username()))).thenReturn(userOptional);
    when(mockPasswordRepository.findByUserId(eq(userEntity.getId()))).thenReturn(passwordEntity);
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
    verify(mockPasswordEncoder).matches(eq(dto.password()), eq(passwordEntity.getPasswordHash()));
  }
}
