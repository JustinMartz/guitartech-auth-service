package tech.guitar.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.VerificationCodeDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.repository.PasswordRepository;
import tech.guitar.auth.repository.RoleRepository;
import tech.guitar.auth.repository.UserRepository;

@DisplayName("TokenController")
@AutoConfigureRestTestClient
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class TokenControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String TOKENS_PATH = "/tokens";
  private static final String VERIFICATIONS_PATH = "/verifications";
  private static final String USERS_PATH = "/users";

  private static final String USERNAME = "logingary";
  private static final String PASSWORD = "Password#5000";
  private static final String EMAIL = "logingary@google.com";

  private static final String NEW_USERNAME = "bobtheuser";
  private static final String NEW_PASSWORD = "Password#4000";
  private static final String NEW_EMAIL = "bob@microsoft.com";

  private static final String INVALID_USERNAME = "lawrence";
  private static final String INVALID_PASSWORD = "Password#5150";

  private static final String INVALID_CODE_MESSAGE =
      "That verification code is invalid. Please try again.";
  private static final String INVALID_VERIFICATION_CODE = "31337S";

  @Autowired private UserRepository userRepository;
  @Autowired private PasswordRepository passwordRepository;
  @Autowired private PasswordEncoder passwordEncoder;
  @Autowired private RoleRepository roleRepository;

  @LocalServerPort int port;

  @BeforeEach
  void setup() {
    UserEntity existingUserEntity =
        new UserEntity()
            .setUsername(USERNAME)
            .setEmail(EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRegistered(true);
    UserEntity savedUserEntity = userRepository.save(existingUserEntity);

    String passwordHash = passwordEncoder.encode(PASSWORD);
    PasswordEntity existingPasswordEntity =
        new PasswordEntity().setUser(savedUserEntity).setPasswordHash(passwordHash);
    passwordRepository.save(existingPasswordEntity);

    RoleEntity defaultRole = new RoleEntity(null, "PLAYER", "GuitarTech Player", null);
    roleRepository.save(defaultRole);
  }

  @AfterEach
  void tearDown() {
    passwordRepository.deleteAll();
    userRepository.deleteAll();
    roleRepository.deleteAll();
  }

  @Test
  @DisplayName("login() should return 200 when login is valid")
  void loginShouldReturn200WhenValidLogin(@Autowired RestTestClient restClient) {
    // Arrange
    LoginDto loginDto = new LoginDto(USERNAME, PASSWORD);

    // Act
    RestTestClient.ResponseSpec spec =
        restClient
            .post()
            .uri(BASE_URL + port + TOKENS_PATH)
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
    assertThat(response).bodyJson().extractingPath("token_expires_at").isNotEmpty();
  }

  @Test
  @DisplayName("login() should return 401 when password is invalid")
  void loginShouldReturn401WhenPasswordInvalid(@Autowired RestTestClient restClient) {
    // Arrange
    LoginDto loginDto = new LoginDto(USERNAME, INVALID_PASSWORD);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + TOKENS_PATH)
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
    LoginDto loginDto = new LoginDto(INVALID_USERNAME, PASSWORD);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + TOKENS_PATH)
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
  @DisplayName("login() should return 400 when invalid property name")
  void login_ShouldReturn_400WhenInvalidDto(@Autowired RestTestClient restClient) {
    // Arrange
    VerificationCodeDto dto = new VerificationCodeDto(INVALID_VERIFICATION_CODE);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + TOKENS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\"Unknown property 'verification_code' in request"
                + " body.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("login() should return 400 when invalid property type")
  void login_ShouldReturn_400WhenInvalidDtoFormat(@Autowired RestTestClient restClient) {
    // Arrange
    String jsonPayload =
        """
        {
          "username": "blag"
          "email": "test@test.com"
        }
        """;

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + TOKENS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(jsonPayload)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Invalid request body format.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("completeRegistration() should return JWT when given valid DTO")
  void completeRegistrationWithValidDtoShouldReturnSuccessfully(
      @Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto dto = new RegistrationDto(NEW_USERNAME, NEW_PASSWORD, NEW_EMAIL);

    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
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
            .uri(BASE_URL + port + TOKENS_PATH + VERIFICATIONS_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(verificationCodeDto)
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(completeRegSpec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.CREATED);
    assertThat(response).hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
    assertThat(response).bodyJson().extractingPath("id").isNotNull();
    assertThat(response).bodyJson().extractingPath("username").isEqualTo(dto.username());
  }

  @Test
  @DisplayName("completeRegistration() should return message when code invalid")
  void completeRegistrationWithInvalidDtoShouldReturnMessage(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);

    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .exchange();

    VerificationCodeDto verificationCodeDto = new VerificationCodeDto(INVALID_VERIFICATION_CODE);

    // Act
    RestTestClient.ResponseSpec completeRegSpec =
        restClient
            .post()
            .uri(BASE_URL + port + TOKENS_PATH + VERIFICATIONS_PATH)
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
