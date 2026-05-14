package tech.guitar.auth.controller;

import static org.mockito.Mockito.verify;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.annotation.Transactional;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.dto.VerificationCodeDto;

@DisplayName("PasswordController")
@AutoConfigureRestTestClient
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class PasswordControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String PASSWORD_PATH = "/api/password";
  private static final String INITIATE_REGISTRATION_PATH = "/api/registration/initiate";
  private static final String COMPLETE_REGISTRATION_PATH = "/api/registration/complete";

  private static final String EXISTING_USERNAME = "gary";
  private static final String EXISTING_PASSWORD = "Password#5000";
  private static final String EXISTING_EMAIL = "gary@google.com";

  private static final String NEW_PASSWORD = "Password#6000";
  private static final String INVALID_PASSWORD = "scoobertdoobert";

  private static final String PASSWORD_UPDATED_MESSAGE = "Password updated successfully.";
  private static final String INVALID_PASSWORD_MESSAGE =
      "Password must contain at least one uppercase letter and one special character (!@#$%^&*),"
          + " and cannot have consecutive spaces.";

  @LocalServerPort int port;

  private UserJwtDto registrationResponse;

  @BeforeEach
  void setup(@Autowired RestTestClient restClient) {
    RegistrationDto registrationDto =
        new RegistrationDto(EXISTING_USERNAME, EXISTING_PASSWORD, EXISTING_EMAIL);
    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(registrationDto)
        .exchange()
        .expectStatus()
        .isOk();

    ArgumentCaptor<SimpleMailMessage> messageCaptor =
        ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mailSender).send(messageCaptor.capture());

    String emailBody = messageCaptor.getValue().getText();
    String extractedCode = extractCode(emailBody);

    VerificationCodeDto verificationCodeDto = new VerificationCodeDto(extractedCode);

    registrationResponse =
        restClient
            .post()
            .uri(BASE_URL + port + COMPLETE_REGISTRATION_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(verificationCodeDto)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(UserJwtDto.class)
            .getResponseBody();
    ;
  }

  @Test
  @DisplayName("updatePassword() should return successfully when valid password given")
  void updatePasswordShouldReturn200WhenValidPassword(@Autowired RestTestClient restClient) {
    // Arrange
    PasswordDto dto = new PasswordDto(NEW_PASSWORD);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + PASSWORD_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(dto)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .json(
            "{\"message\":\""
                + PASSWORD_UPDATED_MESSAGE
                + "\", \"httpStatus\":"
                + HttpStatus.OK.value()
                + "}");
  }

  @Test
  @DisplayName("updatePassword() should throw when given invalid password")
  void updatePasswordShouldThrowWhenInvalidPassword(@Autowired RestTestClient restClient) {
    // Arrange
    PasswordDto dto = new PasswordDto(INVALID_PASSWORD);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + PASSWORD_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(dto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\""
                + INVALID_PASSWORD_MESSAGE
                + "\", \"httpStatus\":"
                + HttpStatus.BAD_REQUEST.value()
                + "}");
  }

  private String extractCode(String body) {
    Pattern pattern = Pattern.compile("Verification code:\\s*([A-Z0-9]+)");
    Matcher matcher = pattern.matcher(body);

    if (matcher.find()) {
      return matcher.group(1);
    }

    throw new IllegalStateException("Verification code not found in email body!");
  }
}
