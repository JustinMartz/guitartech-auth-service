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
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.VerificationCodeDto;

@DisplayName("RegistrationController")
@AutoConfigureRestTestClient
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class RegistrationControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String INITIATE_REGISTRATION_PATH = "/api/registration/initiate";
  private static final String COMPLETE_REGISTRATION_PATH = "/api/registration/complete";

  private static final String USERNAME = "gary";
  private static final String PASSWORD = "Password#5000";
  private static final String EMAIL = "gary@google.com";

  private static final String INVALID_LENGTH_USERNAME = "a";
  private static final String INVALID_CHARACTERS_USERNAME = "/garytheslash/";
  private static final String INVALID_EMAIL = "lawrence!google.com";
  private static final String INVALID_LENGTH_PASSWORD = "A$";
  private static final String INVALID_CHARACTERS_PASSWORD = "aabbcc11";
  private static final String INVALID_VERIFICATION_CODE = "31337S";

  private static final String VERIFICATION_CODE_SENT_MESSAGE = "Verification code sent via email.";
  private static final String INVALID_CODE_MESSAGE =
      "That verification code is invalid. Please try again.";

  @LocalServerPort int port;

  @Test
  @DisplayName("initiateRegistration() should return succesfully when given valid DTO")
  void initiateRegistrationWithValidDtoShouldReturnSuccessfully(
      @Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);

    // Act
    RestTestClient.ResponseSpec spec =
        restClient
            .post()
            .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(dto)
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(spec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.OK);
    assertThat(response).hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
    assertThat(response)
        .bodyJson()
        .extractingPath("message")
        .isEqualTo(VERIFICATION_CODE_SENT_MESSAGE);
    assertThat(response).bodyJson().extractingPath("httpStatus").isEqualTo(HttpStatus.OK.value());
  }

  @Test
  @DisplayName("initiateRegistration() should return 400 when invalid username")
  void initiateRegistrationShouldReturn400WhenInvalidUsername(
      @Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto invalidLengthDto =
        new RegistrationDto(INVALID_LENGTH_USERNAME, PASSWORD, EMAIL);
    RegistrationDto invalidCharsDto =
        new RegistrationDto(INVALID_CHARACTERS_USERNAME, PASSWORD, EMAIL);
    RegistrationDto emptyUsernameDto = new RegistrationDto(null, PASSWORD, EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidLengthDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Username must be between 3 and 32 characters.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidCharsDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\"Username can only contain letters, numbers, dots, underscores, and"
                + " hyphens.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(emptyUsernameDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Username is required.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("initiateRegistration() should return 400 when invalid email")
  void initiateRegistrationShouldReturn400WhenInvalidEmail(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto invalidEmailDto = new RegistrationDto(USERNAME, PASSWORD, INVALID_EMAIL);
    RegistrationDto emptyEmailDto = new RegistrationDto(USERNAME, PASSWORD, null);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidEmailDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Email address must be valid.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(emptyEmailDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Email address is required.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("initiateRegistration() should return 400 when invalid password")
  void initiateRegistrationShouldReturn400WhenInvalidPassword(
      @Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto invalidLengthDto =
        new RegistrationDto(USERNAME, INVALID_LENGTH_PASSWORD, EMAIL);
    RegistrationDto invalidCharsDto =
        new RegistrationDto(USERNAME, INVALID_CHARACTERS_PASSWORD, EMAIL);
    RegistrationDto emptyPasswordDto = new RegistrationDto(USERNAME, null, EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidLengthDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Password must be at least 8 characters.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidCharsDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\"Password must contain at least one uppercase letter and one special"
                + " character (!@#$%^&*), and cannot have consecutive"
                + " spaces.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(emptyPasswordDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Password is required.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("completeRegistration() should return JWT when given valid DTO")
  void completeRegistrationWithValidDtoShouldReturnSuccessfully(
      @Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);

    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .exchange();

    ArgumentCaptor<SimpleMailMessage> messageCaptor =
        ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mailSender).send(messageCaptor.capture());

    String emailBody = messageCaptor.getValue().getText();
    String extractedCode = extractCode(emailBody);

    VerificationCodeDto verificationCodeDto = new VerificationCodeDto(extractedCode);

    // Act
    RestTestClient.ResponseSpec completeRegSpec =
        restClient
            .post()
            .uri(BASE_URL + port + COMPLETE_REGISTRATION_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(verificationCodeDto)
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(completeRegSpec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.CREATED);
    assertThat(response).hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
    assertThat(response).bodyJson().extractingPath("id").isEqualTo(1);
    assertThat(response).bodyJson().extractingPath("username").isEqualTo(dto.username());
  }

  @Test
  @DisplayName("completeRegistration() should return message when code invalid")
  void completeRegistrationWithInvalidDtoShouldReturnMessage(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);

    restClient
        .post()
        .uri(BASE_URL + port + INITIATE_REGISTRATION_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .exchange();

    VerificationCodeDto verificationCodeDto = new VerificationCodeDto(INVALID_VERIFICATION_CODE);

    // Act
    RestTestClient.ResponseSpec completeRegSpec =
        restClient
            .post()
            .uri(BASE_URL + port + COMPLETE_REGISTRATION_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(verificationCodeDto)
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(completeRegSpec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.UNAUTHORIZED);
    assertThat(response).hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
    assertThat(response).bodyJson().extractingPath("message").isEqualTo(INVALID_CODE_MESSAGE);
    assertThat(response)
        .bodyJson()
        .extractingPath("httpStatus")
        .isEqualTo(HttpStatus.UNAUTHORIZED.value());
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
