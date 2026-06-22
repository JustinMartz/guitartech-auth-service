package tech.guitar.auth.service;

import tech.guitar.auth.exception.GuitarTechApiMessage;

// TODO: more generic CodeDeliveryService or something
public interface EmailService {
  // TODO: VerificationCode as parameter
  GuitarTechApiMessage sendVerificationCode(String verificationCode, String recipient);
}
