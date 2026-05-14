package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.UserNotFoundException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.UserRepository;

@DisplayName("UserService")
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
  private static final String EMAIL = "kurtloder@gmail.com";
  private static final String USERNAME = "k_unit";
  private static final String PASSWORD = "17#Password";
  private static final String USER_ID = "1";
  private static final Long USER_ID_TO_UPDATE = 2L;
  private static final String ROLE_AUTHORITY = "ROLE_PLAYER";
  private static final String ROLE_ADMIN = "ROLE_ADMIN";
  private static final String NEW_USERNAME = "k_dawg";
  private static final String ROLE_UPDATED_SUCCESS_MESSAGE = "Role updated successfully.";
  private static final String ACCESS_DENIED_EXCEPTION_MESSAGE = "Only admins can update roles.";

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
            .setRegistered(false)
            .setRole(Role.PLAYER);

    when(mockUserRepository.save(any(UserEntity.class))).thenReturn(userEntity);

    // Act
    User user = userService.saveUnregisteredUser(dto);

    // Assert
    assertNotNull(user);
    assertEquals(USERNAME, user.getUsername());
    assertEquals(EMAIL, user.getEmail());
    assertEquals(false, user.isRegistered());

    verify(mockUserRepository).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("updateUsername() should return update DTO when succesful")
  void updateUsernameReturnsDto() {
    // Arrange
    Authentication authentication =
        new UsernamePasswordAuthenticationToken(
            USER_ID, null, AuthorityUtils.createAuthorityList(ROLE_AUTHORITY));
    UpdateUserDto dto = new UpdateUserDto(NEW_USERNAME);
    UserEntity userEntity =
        new UserEntity()
            .setExternalId(UUID.randomUUID())
            .setEmail(EMAIL)
            .setUsername(USERNAME)
            .setRole(Role.PLAYER)
            .setId(Long.parseLong(USER_ID));

    when(mockUserRepository.findById(eq(Long.parseLong(USER_ID))))
        .thenReturn(Optional.of(userEntity));
    when(mockUserRepository.save(any(UserEntity.class))).thenReturn(userEntity);

    // Act
    UpdatedUserResponseDto updatedDto = userService.updateUsername(authentication, dto);

    // Assert
    assertNotNull(updatedDto);

    verify(mockUserRepository).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("updateUsername() throws when username not found")
  void updateUsernameThrowsWhenNotFound() {
    // Arrange
    Authentication authentication =
        new UsernamePasswordAuthenticationToken(
            USER_ID, null, AuthorityUtils.createAuthorityList(ROLE_AUTHORITY));
    UpdateUserDto dto = new UpdateUserDto(NEW_USERNAME);

    // Act
    UserNotFoundException thrown =
        assertThrows(
            UserNotFoundException.class, () -> userService.updateUsername(authentication, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(new UserNotFoundException().getMessage(), thrown.getMessage());

    verify(mockUserRepository, times(0)).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("updateUsername() should return same DTO if matching username provided")
  void updateUsernameShouldReturnsSameDtoIfSameUsername() {
    // Arrange
    Authentication authentication =
        new UsernamePasswordAuthenticationToken(
            USER_ID, null, AuthorityUtils.createAuthorityList(ROLE_AUTHORITY));
    UpdateUserDto dto = new UpdateUserDto(NEW_USERNAME);

    UserEntity userEntity =
        new UserEntity()
            .setExternalId(UUID.randomUUID())
            .setEmail(EMAIL)
            .setUsername(USERNAME)
            .setRole(Role.PLAYER)
            .setId(Long.parseLong(USER_ID));

    when(mockUserRepository.findById(eq(Long.parseLong(USER_ID))))
        .thenReturn(Optional.of(userEntity));
    when(mockUserRepository.existsByUsername(eq(dto.username()))).thenReturn(true);

    // Act
    UsernameExistsException thrown =
        assertThrows(
            UsernameExistsException.class, () -> userService.updateUsername(authentication, dto));

    // Assert
    assertNotNull(thrown);
    assertEquals(new UsernameExistsException(NEW_USERNAME).getMessage(), thrown.getMessage());

    verify(mockUserRepository, times(0)).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("updateRole() should return success message when ADMIN")
  void updateRoleShouldReturnSuccessMessage() {
    // Arrange
    Authentication authentication =
        new UsernamePasswordAuthenticationToken(
            USER_ID, null, AuthorityUtils.createAuthorityList(ROLE_ADMIN));
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.toString());
    UserEntity userEntity =
        new UserEntity()
            .setExternalId(UUID.randomUUID())
            .setEmail(EMAIL)
            .setUsername(USERNAME)
            .setRole(Role.PLAYER)
            .setId(Long.parseLong(USER_ID));

    when(mockUserRepository.findById(eq(USER_ID_TO_UPDATE))).thenReturn(Optional.of(userEntity));

    // Act
    GuitarTechApiMessage response = userService.updateRole(USER_ID_TO_UPDATE, dto, authentication);

    // Assert
    assertNotNull(response);
    assertEquals(ROLE_UPDATED_SUCCESS_MESSAGE, response.getMessage());
    assertEquals(HttpStatus.OK.value(), response.getHttpStatus());

    verify(mockUserRepository).findById(eq(USER_ID_TO_UPDATE));
    verify(mockUserRepository).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("updateRole() should throw when calling user is not ADMIN")
  void updateRoleShouldThrowWhenNotAdmin() {
    // Arrange
    Authentication authentication =
        new UsernamePasswordAuthenticationToken(
            USER_ID, null, AuthorityUtils.createAuthorityList(ROLE_AUTHORITY));
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.toString());

    // Act
    AccessDeniedException thrown =
        assertThrows(
            AccessDeniedException.class,
            () -> userService.updateRole(USER_ID_TO_UPDATE, dto, authentication));

    // Assert
    assertNotNull(thrown);
    assertEquals(ACCESS_DENIED_EXCEPTION_MESSAGE, thrown.getMessage());

    verify(mockUserRepository, times(0)).save(any(UserEntity.class));
  }

  @Test
  @DisplayName("lockRegistrationForUser() is successful")
  void lockRegistrationForUserIsSuccessful() {
    // Arrange
    User userToLock =
        new User()
            .setUsername(USERNAME)
            .setEmail(EMAIL)
            .setExternalId(UUID.randomUUID())
            .setId(1L)
            .setRole(Role.PLAYER);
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
}
