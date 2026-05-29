package tech.guitar.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import tech.guitar.auth.exception.EmailSendException;

@DisplayName("EmailServiceImpl")
@ExtendWith(MockitoExtension.class)
public class EmailServiceImplTest {
  private static final String FIELD_NAME = "GUITARTECH_EMAIL_ADDRESS";
  private static final String FIELD_VALUE = "noreply@guitartech.app";

  private static final String EXCEPTION_MESSAGE =
      "Something went wrong when trying to send the verificaiton code via email. Please try again"
          + " later.";

  @Mock private JavaMailSender emailSender;

  private EmailServiceImpl emailService;

  @BeforeEach
  void setUp() {
    emailService = new EmailServiceImpl(emailSender);
    ReflectionTestUtils.setField(emailService, FIELD_NAME, FIELD_VALUE);
  }

  @Test
  @DisplayName("sendVerificationCode() should throw EmailSendException when mailSender fails")
  void sendVerificationCodeShouldThrowEmailSendExceptionWhenMailExceptionOccurs() {
    // Arrange
    String mockCode = "123456";
    String mockRecipient = "user@example.com";

    doThrow(new MailSendException("SMTP connection failed"))
        .when(emailSender)
        .send(any(SimpleMailMessage.class));

    // Act
    EmailSendException thrown =
        assertThrows(
            EmailSendException.class,
            () -> {
              emailService.sendVerificationCode(mockCode, mockRecipient);
            });

    // Assert
    assertNotNull(thrown);
    assertEquals(EXCEPTION_MESSAGE, thrown.getMessage());
  }
}
