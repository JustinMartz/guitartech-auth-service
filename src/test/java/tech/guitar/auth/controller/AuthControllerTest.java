package tech.guitar.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;
import org.springframework.transaction.annotation.Transactional;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.RegistrationDto;

@DisplayName("AuthController")
@AutoConfigureRestTestClient
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthControllerTest extends AbstractIntegrationTest {
  @LocalServerPort int port;

  private static final String BASE_URL = "http://localhost:";
  private static final String REGISTER_PATH = "/api/auth/register";
  private static final String LOGIN_PATH = "/api/auth/login";

  private static final String USERNAME = "gary";
  private static final String PASSWORD = "Password#5000";
  private static final String EMAIL = "gary@google.com";

  private static final String DIFFERENT_USERNAME = "lawrence";
  private static final String INVALID_EMAIL = "lawrence!google.com";
  private static final String DIFFERENT_PASSWORD = "Password#5150";

  @Test
  @DisplayName("register() should return succesfully when given valid DTO")
  void registerWithValidDtoShouldReturnSuccessfully(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto dto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);

    // Act
    RestTestClient.ResponseSpec spec =
        restClient
            .post()
            .uri(BASE_URL + port + REGISTER_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(dto)
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(spec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.CREATED);
    assertThat(response).hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
    assertThat(response).bodyJson().extractingPath("username").isEqualTo(USERNAME);
    assertThat(response).bodyJson().extractingPath("token").isNotEmpty();
    assertThat(response).bodyJson().extractingPath("id").isNotEmpty();
    assertThat(response).bodyJson().extractingPath("tokenExpiresAt").isNotEmpty();
  }

  @Test
  @DisplayName("register() should return 400 when username already exists")
  void registerShouldReturn400WhenUsernameExists(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto firstDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    RegistrationDto secondDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(firstDto)
        .exchange()
        .expectStatus()
        .isCreated();

    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(secondDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\"Username 'gary' already exists. Please choose a different"
                + " username.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("register() should return 400 when email already exists")
  void registerShouldReturn400WhenEmailExists(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto firstDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    RegistrationDto secondDto = new RegistrationDto(DIFFERENT_USERNAME, PASSWORD, EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(firstDto)
        .exchange()
        .expectStatus()
        .isCreated();

    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(secondDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\"Email address 'gary@google.com' already exists. Please choose a"
                + " different email address.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("register() should return 400 when username is empty")
  void registerShouldReturn400WhenUsernameEmpty(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto firstDto = new RegistrationDto(null, PASSWORD, EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(firstDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Username is required.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("register() should return 400 when password is empty")
  void registerShouldReturn400WhenPasswordEmpty(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto firstDto = new RegistrationDto(USERNAME, null, EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(firstDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Password is required.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("register() should return 400 when email is invalid")
  void registerShouldReturn400WhenEmailInvalid(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto firstDto = new RegistrationDto(USERNAME, PASSWORD, INVALID_EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(firstDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Email address must be valid.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("login() should return 200 when login is valid")
  void loginShouldReturn200WhenValidLogin(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto registrationDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    LoginDto loginDto = new LoginDto(USERNAME, PASSWORD);

    // Act
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(registrationDto)
        .exchange()
        .expectStatus()
        .isCreated();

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
  @DisplayName("login() should return 401 when username is invalid")
  void loginShouldReturn401WhenUsernameInvalid(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto registrationDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    LoginDto loginDto = new LoginDto(DIFFERENT_USERNAME, PASSWORD);

    // Act
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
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
  @DisplayName("login() should return 401 when password is invalid")
  void loginShouldReturn401WhenPasswordInvalid(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto registrationDto = new RegistrationDto(USERNAME, PASSWORD, EMAIL);
    LoginDto loginDto = new LoginDto(USERNAME, DIFFERENT_PASSWORD);

    // Act
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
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
}
