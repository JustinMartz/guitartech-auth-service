package tech.guitar.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.dto.RegistrationDto;

@DisplayName("AuthController")
@AutoConfigureRestTestClient
class AuthControllerTest extends AbstractIntegrationTest {
  @LocalServerPort int port;

  private static final String BASE_URL = "http://localhost:";
  private static final String REGISTER_PATH = "/api/auth/register";

  private static final String USERNAME = "gary";
  private static final String PASSWORD = "Password#5000";
  private static final String EMAIL = "gary@google.com";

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
}
