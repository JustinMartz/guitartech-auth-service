package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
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
  }

  void shouldThrowWhenDuplicateUsernameExists() {}

  void shouldThrowWhenDuplicateEmailExists() {}
}
