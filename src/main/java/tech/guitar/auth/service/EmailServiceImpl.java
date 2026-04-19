package tech.guitar.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tech.guitar.auth.exception.EmailSendException;
import tech.guitar.auth.exception.GuitarTechApiMessage;

@Service
public class EmailServiceImpl implements EmailService {
  private static final String EMAIL_SUBJECT = "GuitarTech Verification Code";
  private static final String EMAIL_TEXT = "Verification code: ";
  private static final String VERIFICATION_CODE_SENT_MESSAGE = "Verification code sent via email.";

  @Value("${SMTP_ADDRESS}")
  private String GUITARTECH_EMAIL_ADDRESS;

  private JavaMailSender emailSender;

  public EmailServiceImpl(JavaMailSender emailSender) {
    this.emailSender = emailSender;
  }

  @Override
  public GuitarTechApiMessage sendVerificationCode(String verificationCode, String recipient) {
    SimpleMailMessage email = new SimpleMailMessage();
    email.setFrom(GUITARTECH_EMAIL_ADDRESS);
    email.setTo(recipient);
    email.setSubject(EMAIL_SUBJECT);
    email.setText(EMAIL_TEXT + verificationCode);

    GuitarTechApiMessage apiMessage =
        new GuitarTechApiMessage(VERIFICATION_CODE_SENT_MESSAGE, HttpStatus.OK);
        
    try {
      emailSender.send(email);

      return apiMessage;
    } catch (MailException e) {
      throw new EmailSendException();
    }
  }
}
