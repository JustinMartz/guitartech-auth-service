package tech.guitar.auth.service;

import tech.guitar.auth.exception.GuitarTechApiMessage;

public interface EmailService {
  GuitarTechApiMessage sendVerificationCode(String verificationCode, String recipient);
}
