package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tech.guitar.auth.domain.VerificationCode;
import tech.guitar.auth.entity.EmailVerificationCodeEntity;
import tech.guitar.auth.repository.VerificationRepository;

@DisplayName("VerificationService")
@ExtendWith(MockitoExtension.class)
public class VerificationServiceTest {
  private static final String ALLOWABLE_VALUES_REGEX = "^[0-9A-Z]*$";
  private static final String EMAIL = "bob@bob.com";

  @Mock private VerificationRepository mockVerificationRepository;

  @InjectMocks private VerificationServiceImpl verificationService;

  @Test
  @DisplayName("generateCode() should return code within allowable values")
  void generateCodeShouldReturnCode() {
    // Act
    String code = verificationService.generateCode();

    // Assert
    assertNotNull(code);
    assertTrue(code.matches(ALLOWABLE_VALUES_REGEX));
  }

  @Test
  @DisplayName("saveVerificationCode() should return entity")
  void saveVerificationCodeShouldReturnEntity() {
    // Arrange
    String code = verificationService.generateCode();
    EmailVerificationCodeEntity savedEmailVerificationEntity =
        new EmailVerificationCodeEntity()
            .setCode(code)
            .setUserEmail(EMAIL)
            .setInvalid(false)
            .setExpiresAt(Instant.now().plus(Duration.ofMinutes(10)));

    when(mockVerificationRepository.save(any(EmailVerificationCodeEntity.class)))
        .thenReturn(savedEmailVerificationEntity);

    // Act
    EmailVerificationCodeEntity emailVerificationCodeEntity =
        verificationService.saveVerificationCode(code, EMAIL);

    // Assert
    assertNotNull(emailVerificationCodeEntity);
    assertEquals(code, emailVerificationCodeEntity.getCode());
    assertEquals(EMAIL, emailVerificationCodeEntity.getUserEmail());
    assertEquals(false, emailVerificationCodeEntity.isInvalid());
    assertTrue(Instant.now().isBefore(emailVerificationCodeEntity.getExpiresAt()));

    verify(mockVerificationRepository).save(any(EmailVerificationCodeEntity.class));
  }

  @Test
  @DisplayName("getCountOfRecentCodes() should return count")
  void getCountOfRecentCodesShouldReturnCount() {
    // Arrange
    List<EmailVerificationCodeEntity> codes =
        List.of(
            new EmailVerificationCodeEntity()
                .setCode(UUID.randomUUID().toString())
                .setUserEmail(EMAIL)
                .setInvalid(false)
                .setExpiresAt(Instant.now()),
            new EmailVerificationCodeEntity()
                .setCode(UUID.randomUUID().toString())
                .setUserEmail(EMAIL)
                .setInvalid(false)
                .setExpiresAt(Instant.now()));
    when(mockVerificationRepository.findByExpiresAtGreaterThanEqualAndUserEmailEquals(
            any(Instant.class), eq(EMAIL)))
        .thenReturn(codes);

    // Act
    int count = verificationService.getCountOfRecentCodes(EMAIL);

    // Assert
    assertEquals(codes.size(), count);

    verify(mockVerificationRepository)
        .findByExpiresAtGreaterThanEqualAndUserEmailEquals(any(Instant.class), eq(EMAIL));
  }

  @Test
  @DisplayName("invalidateUnexpiredCodes() should call repository")
  void invalidateUnexpiredCodesShouldDoJustThat() {
    List<EmailVerificationCodeEntity> codes =
        List.of(
            new EmailVerificationCodeEntity()
                .setCode(UUID.randomUUID().toString())
                .setUserEmail(EMAIL)
                .setInvalid(false)
                .setExpiresAt(Instant.now()),
            new EmailVerificationCodeEntity()
                .setCode(UUID.randomUUID().toString())
                .setUserEmail(EMAIL)
                .setInvalid(false)
                .setExpiresAt(Instant.now()));

    when(mockVerificationRepository.findByExpiresAtGreaterThanEqualAndUserEmailEquals(
            any(Instant.class), eq(EMAIL)))
        .thenReturn(codes);

    // Act
    verificationService.invalidateUnexpiredCodes(EMAIL);

    // Assert
    verify(mockVerificationRepository)
        .findByExpiresAtGreaterThanEqualAndUserEmailEquals(any(Instant.class), eq(EMAIL));
    verify(mockVerificationRepository).saveAll(any());
  }

  @Test
  @DisplayName("validateCode() should return true if code is valid")
  void validateCodeShouldReturnTrueIfValidCode() {
    // Arrange
    String validCode = UUID.randomUUID().toString();
    EmailVerificationCodeEntity codeEntity =
        new EmailVerificationCodeEntity()
            .setCode(validCode)
            .setUserEmail(EMAIL)
            .setExpiresAt(Instant.now().plus(Duration.ofMinutes(1)));
    VerificationCode verificationCode = new VerificationCode(validCode, EMAIL);
    Optional<EmailVerificationCodeEntity> codeOptional = Optional.of(codeEntity);

    when(mockVerificationRepository.findByCode(eq(validCode.toUpperCase())))
        .thenReturn(codeOptional);

    // Act
    boolean isCodeValid = verificationService.validateCode(verificationCode);

    // Assert
    assertTrue(isCodeValid);

    verify(mockVerificationRepository).findByCode(eq(validCode.toUpperCase()));
  }

  @Test
  @DisplayName("validateCode() should return false if code is invalid")
  void validateCodeShouldReturnFalseIfInvalidCode() {
    // Arrange
    String invalidCode = UUID.randomUUID().toString();
    VerificationCode verificationCode = new VerificationCode(invalidCode);
    EmailVerificationCodeEntity codeEntity =
        new EmailVerificationCodeEntity()
            .setCode(UUID.randomUUID().toString())
            .setUserEmail(EMAIL)
            .setExpiresAt(Instant.now().plus(Duration.ofMinutes(1)))
            .setInvalid(true);
    Optional<EmailVerificationCodeEntity> codeOptional = Optional.of(codeEntity);

    when(mockVerificationRepository.findByCode(eq(invalidCode.toUpperCase())))
        .thenReturn(codeOptional);

    // Act
    boolean isCodeValid = verificationService.validateCode(verificationCode);

    // Assert
    assertFalse(isCodeValid);

    verify(mockVerificationRepository).findByCode(eq(invalidCode.toUpperCase()));
  }

  @Test
  @DisplayName("getEmailAddressByCode() should return email")
  void getEmailAddressByCodeShouldReturnEmail() {
    // Arrange
    String code = UUID.randomUUID().toString();
    VerificationCode verificationCode = new VerificationCode(code);
    EmailVerificationCodeEntity codeEntity =
        new EmailVerificationCodeEntity()
            .setCode(code)
            .setUserEmail(EMAIL)
            .setExpiresAt(Instant.now().plus(Duration.ofMinutes(1)));
    Optional<EmailVerificationCodeEntity> codeOptional = Optional.of(codeEntity);

    when(mockVerificationRepository.findByCode(eq(code))).thenReturn(codeOptional);

    // Act
    String emailAddress = verificationService.getEmailAddressByCode(verificationCode);

    // Assert
    assertNotNull(emailAddress);
    assertEquals(codeEntity.getUserEmail(), emailAddress);

    verify(mockVerificationRepository).findByCode(eq(code));
  }

  @Test
  @DisplayName("getEmailAddressByCode() should return null when no code exists")
  void getEmailAddressByCodeShouldReturnNullWhenNoCode() {
    // Arrange
    String code = UUID.randomUUID().toString();
    VerificationCode verificationCode = new VerificationCode(code);

    when(mockVerificationRepository.findByCode(eq(code))).thenReturn(Optional.empty());

    // Act
    String emailAddress = verificationService.getEmailAddressByCode(verificationCode);

    // Assert
    assertNull(emailAddress);

    verify(mockVerificationRepository).findByCode(eq(code));
  }
}
