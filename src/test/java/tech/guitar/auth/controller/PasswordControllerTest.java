package tech.guitar.auth.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.annotation.Transactional;

import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UserJwtDto;

@DisplayName("PasswordController")
@AutoConfigureRestTestClient
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class PasswordControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String PASSWORD_PATH = "api/password";
  private static final String USERS_PATH = "/api/users";
  private static final String REGISTRATION_PATH = "/api/registration";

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
  void registerUser(@Autowired RestTestClient restClient) {
    RegistrationDto registrationDto =
        new RegistrationDto(EXISTING_USERNAME, EXISTING_PASSWORD, EXISTING_EMAIL);
    registrationResponse =
        restClient
            .post()
            .uri(BASE_URL + port + REGISTRATION_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(registrationDto)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(UserJwtDto.class)
            .getResponseBody();
  }

  @Test
  @DisplayName("updatePassword() should return successfully when valid password given")
  void updatePasswordShouldReturn200WhenValidPassword(@Autowired RestTestClient restClient) {
    // Arrange
    PasswordDto dto = new PasswordDto(NEW_PASSWORD);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + PASSWORD_PATH)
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
        .uri(BASE_URL + port + USERS_PATH + PASSWORD_PATH)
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
}
