package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.UserNotFoundException;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.UserRepository;

@DisplayName("UserServiceImpl")
@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
  private static final String EMAIL = "kurtloder@gmail.com";
  private static final String USERNAME = "k_unit";
  private static final String PASSWORD = "17#Password";
  private static final String USER_ID = "1";
  private static final String NEW_USERNAME = "k_dawg";

  @Mock private UserRepository mockUserRepository;

  @InjectMocks private UserServiceImpl userService;

  @Test
  @DisplayName("saveUnregisteredUser() returns User")
  void saveUnregisteredUserReturnsUser() {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    UserEntity userEntity =
        new UserEntity()
            .setEmail(dto.email())
            .setUsername(dto.username())
            .setExternalId(UUID.randomUUID())
            .setId(1L)
            .setRegistered(false);
    User user =
        User.builder()
            .email(dto.email())
            .username(dto.username())
            .externalId(UUID.randomUUID())
            .id(1L)
            .isRegistered(false)
            .build();

    when(mockUserRepository.save(any(UserEntity.class))).thenReturn(userEntity);

    // Act
    User savedUser = userService.saveUnregisteredUser(user);

    // Assert
    assertNotNull(savedUser);
    assertEquals(USERNAME, savedUser.getUsername());
    assertEquals(EMAIL, savedUser.getEmail());
    assertEquals(false, savedUser.isRegistered());

    verify(mockUserRepository).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("updateUsername() should return updated User when succesful")
  void updateUsernameReturnsUser() {
    // Arrange
    UserEntity savedUserEntity =
        new UserEntity()
            .setExternalId(UUID.randomUUID())
            .setEmail(EMAIL)
            .setUsername(NEW_USERNAME)
            .setId(Long.parseLong(USER_ID));
    User user =
        User.builder()
            .externalId(UUID.randomUUID())
            .email(EMAIL)
            .username(NEW_USERNAME)
            .id(1L)
            .build();

    when(mockUserRepository.save(any(UserEntity.class))).thenReturn(savedUserEntity);

    // Act
    User updatedUser = userService.updateUsername(user);

    // Assert
    assertNotNull(updatedUser);
    assertEquals(updatedUser.getUsername(), user.getUsername());

    verify(mockUserRepository).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("lockRegistrationForUser() is successful")
  void lockRegistrationForUserIsSuccessful() {
    // Arrange
    User userToLock =
        User.builder().username(USERNAME).email(EMAIL).externalId(UUID.randomUUID()).id(1L).build();
    UserEntity userEntityToLock =
        UserMapper.toEntity(userToLock).setRegistrationLockedOn(Instant.now());

    when(mockUserRepository.save(any(UserEntity.class))).thenReturn(userEntityToLock);

    // Act
    User user = userService.lockRegistrationForUser(userToLock);

    // Assert
    assertNotNull(user);
    assertNotNull(user.getRegistrationLockedOn());

    verify(mockUserRepository).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("deleteUser() should delete User")
  void deleteUser_shouldDelete_User() {
    // Arrange
    User user =
        User.builder().email(EMAIL).username(USERNAME).id(1L).externalId(UUID.randomUUID()).build();

    // Act
    userService.deleteUser(user);

    // Assert

    verify(mockUserRepository).delete(any(UserEntity.class));
  }

  @Test
  @DisplayName("getUserByExternalId() should return User when successful")
  void getUserByExternalId_ShouldReturn_User() {
    UUID externalId = UUID.randomUUID();
    Set<RoleEntity> roles = Set.of();
    UserEntity userEntity = new UserEntity(USERNAME, EMAIL, externalId, roles, true);

    when(mockUserRepository.findByExternalId(eq(externalId))).thenReturn(Optional.of(userEntity));

    // Act
    User returnedUser = userService.getUserByExternalId(externalId);

    // Assert
    assertNotNull(returnedUser);
    assertEquals(externalId, returnedUser.getExternalId());
    assertEquals(USERNAME, returnedUser.getUsername());
    assertEquals(EMAIL, returnedUser.getEmail());

    verify(mockUserRepository).findByExternalId(eq(externalId));
  }

  @Test
  @DisplayName("getUserByExternalId() should return UserNotFoundException when failed")
  void getUserByExternalId_ShouldReturn_Exception() {
    // Act
    UserNotFoundException thrown =
        assertThrows(
            UserNotFoundException.class, () -> userService.getUserByExternalId(UUID.randomUUID()));

    // Assert
    assertNotNull(thrown);
    assertEquals("User not found.", thrown.getMessage());
  }
}
