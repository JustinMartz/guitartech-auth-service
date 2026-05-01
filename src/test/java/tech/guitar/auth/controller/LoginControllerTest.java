package tech.guitar.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;
import org.springframework.transaction.annotation.Transactional;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.VerificationCodeDto;

@DisplayName("LoginController")
@AutoConfigureRestTestClient
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class LoginControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String LOGIN_PATH = "/api/login";
  private static final String INITIATE_REGISTRATION_PATH = "/api/registration/initiate";
  private static final String COMPLETE_REGISTRATION_PATH = "/api/registration/complete";

  private static final String USERNAME = "gary";
  private static final String PASSWORD = "Password#5000";
  private static final String EMAIL = "gary@google.com";

  private static final String DIFFERENT_USERNAME = "lawrence";
  private static final String DIFFERENT_PASSWORD = "Password#5150";

  @LocalServerPort int port;

  @Test
  @DisplayName("login() should return 200 when login is valid")
  void loginShouldReturn200WhenValidLogin(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto registrationDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    LoginDto loginDto = new LoginDto(USERNAME, PASSWORD);

    // Act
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

    restClient
        .post()
        .uri(BASE_URL + port + COMPLETE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(verificationCodeDto)
        .exchange();

    RestTestClient.ResponseSpec spec =
        restClient
            .post()
            .uri(BASE_URL + port + LOGIN_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(loginDto)
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(spec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.OK);
    assertThat(response).hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
    assertThat(response).bodyJson().extractingPath("username").isEqualTo(USERNAME);
    assertThat(response).bodyJson().extractingPath("token").isNotEmpty();
    assertThat(response).bodyJson().extractingPath("id").isNotEmpty();
    assertThat(response).bodyJson().extractingPath("tokenExpiresAt").isNotEmpty();
  }

  @Test
  @DisplayName("login() should return 401 when password is invalid")
  void loginShouldReturn401WhenPasswordInvalid(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto registrationDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    LoginDto loginDto = new LoginDto(USERNAME, DIFFERENT_PASSWORD);

    // Act
    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(registrationDto)
        .exchange()
        .expectStatus()
        .isCreated();

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + LOGIN_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(loginDto)
        .exchange()
        .expectStatus()
        .isUnauthorized()
        .expectBody()
        .json(
            "{\"message\":\"Invalid username or password. Please try again.\",\"httpStatus\":401}");
  }

  @Test
  @DisplayName("login() should return 401 when username is invalid")
  void loginShouldReturn401WhenUsernameInvalid(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto registrationDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    LoginDto loginDto = new LoginDto(DIFFERENT_USERNAME, PASSWORD);

    // Act
    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(registrationDto)
        .exchange()
        .expectStatus()
        .isCreated();

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + LOGIN_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(loginDto)
        .exchange()
        .expectStatus()
        .isUnauthorized()
        .expectBody()
        .json(
            "{\"message\":\"Invalid username or password. Please try again.\",\"httpStatus\":401}");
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
