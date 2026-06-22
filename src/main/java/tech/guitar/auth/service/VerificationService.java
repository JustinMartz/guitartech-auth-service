package tech.guitar.auth.service;

import tech.guitar.auth.domain.VerificationCode;
import tech.guitar.auth.entity.EmailVerificationCodeEntity;

public interface VerificationService {
  String generateCode();

  EmailVerificationCodeEntity saveVerificationCode(String code, String emailAddress);

  int getCountOfRecentCodes(String emailAddress);

  void invalidateUnexpiredCodes(String emailAddress);

  boolean validateCode(VerificationCode code);

  String getEmailAddressByCode(VerificationCode code);
}
