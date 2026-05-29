package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.PasswordRepository;

@DisplayName("PasswordServiceImpl")
@ExtendWith(MockitoExtension.class)
public class PasswordServiceImplTest {
  private static final String VALID_PASSWORD = "Password#1000";
  private static final String VALID_EMAIL = "bill@microsoft.com";
  private static final String VALID_USERNAME = "billgates";
  private static final String PASSWORD_HASH = "PASSWORD_HASH";
  private static final String NEW_PASSWORD = "powershellblues";
  private static final String NEW_PASSWORD_HASH = "NEW_PASSWORD_HASH";

  @Mock private PasswordRepository mockPasswordRepository;
  @Mock private PasswordEncoder mockPasswordEncoder;

  @InjectMocks private PasswordServiceImpl passwordService;

  @Test
  @DisplayName("savePassword() should return Password when successful")
  void savePasswordShouldReturnPassword() {
    // Arrange
    User user =
        new User()
            .setUsername(VALID_USERNAME)
            .setEmail(VALID_EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRole(Role.PLAYER)
            .setId(1L);
    Password unsavedPassword = new Password().setPassword(VALID_PASSWORD).setUser(user);
    PasswordEntity savedPassword =
        new PasswordEntity()
            .setId(1L)
            .setPasswordHash(PASSWORD_HASH)
            .setUpdatedAt(Instant.now())
            .setUser(UserMapper.toEntity(user));

    when(mockPasswordEncoder.encode(eq(unsavedPassword.getPassword()))).thenReturn(PASSWORD_HASH);
    when(mockPasswordRepository.save(any(PasswordEntity.class))).thenReturn(savedPassword);

    // Act
    Password returnedPassword = passwordService.savePassword(unsavedPassword);

    // Assert
    assertNotNull(returnedPassword);
    assertEquals(savedPassword.getId(), returnedPassword.getId());
    assertEquals(savedPassword.getPasswordHash(), returnedPassword.getPassword());
    assertEquals(savedPassword.getUser().getId(), returnedPassword.getUser().getId());
    assertNotNull(returnedPassword.getUpdatedAt());

    verify(mockPasswordEncoder).encode(eq(unsavedPassword.getPassword()));
    verify(mockPasswordRepository).save(any(PasswordEntity.class));
  }

  @Test
  @DisplayName("updatePassword() should return Password")
  void updatePasswordShouldReturnPassword() {
    // Arrange
    PasswordDto dto = new PasswordDto(NEW_PASSWORD);
    User user =
        new User()
            .setUsername(VALID_USERNAME)
            .setEmail(VALID_EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRole(Role.PLAYER)
            .setId(1L);
    Long userId = user.getId();
    PasswordEntity passwordEntity =
        new PasswordEntity()
            .setId(1L)
            .setPasswordHash(PASSWORD_HASH)
            .setUpdatedAt(Instant.now())
            .setUser(UserMapper.toEntity(user));
    PasswordEntity updatedPasswordEntity =
        new PasswordEntity()
            .setId(1L)
            .setPasswordHash(PASSWORD_HASH)
            .setUpdatedAt(Instant.now())
            .setUser(UserMapper.toEntity(user))
            .setPasswordHash(NEW_PASSWORD_HASH);

    when(mockPasswordRepository.findByUserId(eq(userId))).thenReturn(Optional.of(passwordEntity));
    when(mockPasswordRepository.save(any(PasswordEntity.class))).thenReturn(updatedPasswordEntity);

    // Act
    passwordService.updatePassword(userId, dto);

    // Assert
    verify(mockPasswordRepository).findByUserId(eq(userId));
    verify(mockPasswordEncoder).matches(any(String.class), any(String.class));
    verify(mockPasswordEncoder).encode(eq(dto.password()));
    verify(mockPasswordRepository)
        .save(eq(passwordEntity)); // Checks object reference, not contents
  }

  @Test
  @DisplayName("deletePasswordByUser() should delete PasswordEntity")
  void deletePasswordByUserShouldDeletePassword() {
    // Arrange
    User user =
        new User()
            .setUsername(VALID_USERNAME)
            .setEmail(VALID_EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRole(Role.PLAYER)
            .setId(1L);

    // Act
    passwordService.deletePasswordByUser(user);

    // Assert
    verify(mockPasswordRepository).deleteByUser(any(UserEntity.class));
  }
}
