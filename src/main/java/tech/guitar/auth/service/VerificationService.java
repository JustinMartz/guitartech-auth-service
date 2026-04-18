package tech.guitar.auth.service;

import tech.guitar.auth.entity.EmailVerificationEntity;

public interface VerificationService {
  String generateCode();

  EmailVerificationEntity saveVerificationCode(String code, String email);
}
