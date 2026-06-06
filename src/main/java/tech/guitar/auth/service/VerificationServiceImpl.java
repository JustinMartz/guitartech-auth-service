package tech.guitar.auth.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.VerificationCode;
import tech.guitar.auth.entity.EmailVerificationCodeEntity;
import tech.guitar.auth.repository.VerificationRepository;

@Service
public class VerificationServiceImpl implements VerificationService {
  private static final int ASCII_0 = 48;
  private static final int ASCII_A = 65;
  private static final int ALLOWABLE_VALUES_ARRAY_LENGTH = 36;
  private static final int EXPIRATION_MINUTES = 10;
  private static final char[] ALLOWABLE_VALUES = generateAllowableValues();

  private VerificationRepository verificationRepository;

  public VerificationServiceImpl(VerificationRepository verificationRepository) {
    this.verificationRepository = verificationRepository;
  }

  @Override
  public String generateCode() {
    SecureRandom secureRandom = new SecureRandom();
    int upperBound = ALLOWABLE_VALUES_ARRAY_LENGTH - 1;
    int lowerBound = 0;
    char[] randomCharacters = new char[6];

    for (int i = 0; i < randomCharacters.length; i++) {
      int randomInt = secureRandom.nextInt(upperBound - lowerBound) + lowerBound;
      randomCharacters[i] = ALLOWABLE_VALUES[randomInt];
    }

    return new String(randomCharacters);
  }

  @Override
  public EmailVerificationCodeEntity saveVerificationCode(String code, String email) {
    EmailVerificationCodeEntity emailVerificationEntity =
        new EmailVerificationCodeEntity().setCode(code).setUserEmail(email).setInvalid(false);
    EmailVerificationCodeEntity savedEmailVerificationEntity =
        verificationRepository.save(emailVerificationEntity);

    return savedEmailVerificationEntity;
  }

  @Override
  public int getCountOfRecentCodes(String emailAddress) {
    List<EmailVerificationCodeEntity> codes =
        verificationRepository.findByExpiresAtGreaterThanEqualAndUserEmailEquals(
            Instant.now().minus(Duration.ofMinutes(EXPIRATION_MINUTES)), emailAddress);

    return codes.size();
  }

  @Override
  public void invalidateUnexpiredCodes(String emailAddress) {
    List<EmailVerificationCodeEntity> codes =
        verificationRepository.findByExpiresAtGreaterThanEqualAndUserEmailEquals(
            Instant.now().minus(Duration.ofMinutes(EXPIRATION_MINUTES)), emailAddress);

    List<EmailVerificationCodeEntity> invalidatedCodes =
        codes.stream().map(code -> code.setInvalid(true)).toList();

    verificationRepository.saveAll(invalidatedCodes);

    return;
  }

  @Override
  public boolean validateCode(VerificationCode code) {
    Optional<EmailVerificationCodeEntity> codeOptional =
        verificationRepository.findByCode(code.getCode().toUpperCase());
    if (codeOptional.isPresent()) {
      EmailVerificationCodeEntity codeEntity = codeOptional.get();
      if (codeEntity.isInvalid() == false && codeEntity.getExpiresAt().isAfter(Instant.now())) {
        return true;
      }
    }

    return false;
  }

  @Override
  public String getEmailAddressByCode(VerificationCode code) {
    Optional<EmailVerificationCodeEntity> codeOptional =
        verificationRepository.findByCode(code.getCode());
    if (codeOptional.isPresent()) {
      EmailVerificationCodeEntity codeEntity = codeOptional.get();

      return codeEntity.getUserEmail();
    }

    return null;
  }

  private static char[] generateAllowableValues() {
    int asciiNumeralIndex = ASCII_0;
    int asciiAlphabetIndex = ASCII_A;
    char[] allowableValues = new char[ALLOWABLE_VALUES_ARRAY_LENGTH];

    for (int i = 0; i < ALLOWABLE_VALUES_ARRAY_LENGTH; i++) {
      // ASCII 0 - 9
      if (i < 10) {
        allowableValues[i] = (char) asciiNumeralIndex++;
        continue;
      }

      // ASCII A - Z
      allowableValues[i] = (char) asciiAlphabetIndex++;
    }

    return allowableValues;
  }
}
