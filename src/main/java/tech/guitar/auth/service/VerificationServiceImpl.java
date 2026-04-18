package tech.guitar.auth.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Service;
import tech.guitar.auth.entity.EmailVerificationEntity;
import tech.guitar.auth.repository.VerificationRepository;

@Service
public class VerificationServiceImpl implements VerificationService {
  private static final int ASCII_0 = 48;
  private static final int ASCII_A = 65;

  private static final char[] ALLOWABLE_VALUES = new char[36];

  private VerificationRepository verificationRepository;

  static {
    int asciiNumeralIndex = ASCII_0;
    int asciiAlphabetIndex = ASCII_A;
    for (int i = 0; i < ALLOWABLE_VALUES.length; i++) {
      // ASCII 0 - 9
      if (i < 10) {
        ALLOWABLE_VALUES[i] = (char) asciiNumeralIndex++;
        continue;
      }

      // ASCII A - Z
      ALLOWABLE_VALUES[i] = (char) asciiAlphabetIndex++;
    }
  }

  public VerificationServiceImpl(VerificationRepository verificationRepository) {
    this.verificationRepository = verificationRepository;
  }

  @Override
  public String generateCode() {
    SecureRandom secureRandom = new SecureRandom();
    int upperBound = ALLOWABLE_VALUES.length - 1;
    int lowerBound = 0;
    char[] randomCharacters = new char[6];

    for (int i = 0; i < randomCharacters.length; i++) {
      int randomInt = secureRandom.nextInt(upperBound - lowerBound) + lowerBound;
      randomCharacters[i] = ALLOWABLE_VALUES[randomInt];
    }

    return new String(randomCharacters);
  }

  @Override
  public EmailVerificationEntity saveVerificationCode(String code, String email) {
    EmailVerificationEntity emailVerificationEntity =
        new EmailVerificationEntity().setCode(code).setUserEmail(email);
    EmailVerificationEntity savedEmailVerificationEntity =
        verificationRepository.save(emailVerificationEntity);

    return savedEmailVerificationEntity;
  }
}
