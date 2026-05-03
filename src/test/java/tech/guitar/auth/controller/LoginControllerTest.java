package tech.guitar.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.repository.PasswordRepository;
import tech.guitar.auth.repository.UserRepository;

@DisplayName("LoginController")
@AutoConfigureRestTestClient
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class LoginControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String LOGIN_PATH = "/api/login";

  private static final String USERNAME = "logingary";
  private static final String PASSWORD = "Password#5000";
  private static final String EMAIL = "logingary@google.com";

  private static final String INVALID_USERNAME = "lawrence";
  private static final String INVALID_PASSWORD = "Password#5150";

  @Autowired private UserRepository userRepository;
  @Autowired private PasswordRepository passwordRepository;
  @Autowired private PasswordEncoder passwordEncoder;

  @LocalServerPort int port;

  @BeforeEach
  void setup() {
    UserEntity existingUserEntity =
        new UserEntity()
            .setUsername(USERNAME)
            .setEmail(EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRole(Role.PLAYER)
            .setRegistered(true);
    UserEntity savedUserEntity = userRepository.save(existingUserEntity);

    String passwordHash = passwordEncoder.encode(PASSWORD);
    PasswordEntity existingPasswordEntity =
        new PasswordEntity().setUser(savedUserEntity).setPasswordHash(passwordHash);
    passwordRepository.save(existingPasswordEntity);
  }

  @AfterEach
  void tearDown() {
    passwordRepository.deleteAll();
    userRepository.deleteAll();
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
    LoginDto loginDto = new LoginDto(USERNAME, INVALID_PASSWORD);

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
    LoginDto loginDto = new LoginDto(INVALID_USERNAME, PASSWORD);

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
