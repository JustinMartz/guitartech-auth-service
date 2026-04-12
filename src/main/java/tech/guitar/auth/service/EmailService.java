package tech.guitar.auth.service;

public interface EmailService {
    void sendVerificationCode(String verificationCode, String recipient);
}
