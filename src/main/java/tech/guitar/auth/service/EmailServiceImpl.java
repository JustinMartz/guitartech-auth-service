package tech.guitar.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
  private static final String EMAIL_SUBJECT = "GuitarTech Verification Code";
  private static final String EMAIL_TEXT = "Verification code: ";

  @Value("${SMTP_ADDRESS}")
  private String GUITARTECH_EMAIL_ADDRESS;

  private JavaMailSender emailSender;

  public EmailServiceImpl(JavaMailSender emailSender) {
    this.emailSender = emailSender;
  }

  @Override
  public void sendVerificationCode(String verificationCode, String recipient) {
    SimpleMailMessage email = new SimpleMailMessage();
    email.setFrom(GUITARTECH_EMAIL_ADDRESS);
    email.setTo(recipient);
    email.setSubject(EMAIL_SUBJECT);
    email.setText(EMAIL_TEXT + verificationCode);

    emailSender.send(email);
  }
}
