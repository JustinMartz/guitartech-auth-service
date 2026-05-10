package tech.guitar.auth.service;

import tech.guitar.auth.entity.EmailVerificationCodeEntity;

public interface VerificationService {
  String generateCode();

  EmailVerificationCodeEntity saveVerificationCode(String code, String emailAddress);

  int getCountOfRecentCodes(String emailAddress);

  void invalidateUnexpiredCodes(String emailAddress);

  boolean validateCode(String verificationCode);

  String getEmailAddressByCode(String verificationCode);

}
