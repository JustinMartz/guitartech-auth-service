package tech.guitar.auth.controller;

import java.util.UUID;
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
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.service.TokenService;

@DisplayName("UserController")
@AutoConfigureRestTestClient
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class UserControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String REGISTER_PATH = "/api/auth/register";
  private static final String USERS_PATH = "/api/users";
  private static final String PASSWORD_PATH = "/password";
  private static final String LOGIN_PATH = "/api/auth/login";

  private static final String EXISTING_USERNAME = "gary";
  private static final String EXISTING_PASSWORD = "Password#5000";
  private static final String EXISTING_EMAIL = "gary@google.com";

  private static final String NEW_USERNAME = "lawrence";
  private static final String NEW_EMAIL = "larry@google.com";
  private static final String NEW_PASSWORD = "Password#6000";

  private static final String INVALID_USERNAME = "ra";
  private static final String INVALID_EMAIL = "larry2google.com";
  private static final String INVALID_PASSWORD = "scoobertdoobert";

  private static final String INVALID_USERNAME_MESSAGE =
      "Username must be between 3 and 32 characters.";
  private static final String INVALID_EMAIL_MESSAGE = "Email must be valid.";
  private static final String PASSWORD_UPDATED_MESSAGE = "Password updated successfully.";
  private static final String INVALID_PASSWORD_MESSAGE =
      "Password must contain at least one uppercase letter and one special character (!@#$%^&*),"
          + " and cannot have consecutive spaces.";
  private static final String NO_AUTH_MESSAGE =
      "Authentication required. Please verify your request is made with a valid Authentication"
          + " Bearer token.";
  private static final String INVALID_ROLE_MESSAGE = "Please provide a valid role.";
  private static final String UPDATE_ROLES_MESSAGE = "Only admins can update roles.";
  private static final String ROLE_UPDATE_SUCCESSFUL_MESSAGE = "Role updated successfully.";
  private static final String EMPTY_ROLE_MESSAGE = "'role' property cannot be empty.";

  @LocalServerPort int port;

  private UserJwtDto registrationResponse;

  @Autowired private TokenService tokenService;

  @BeforeEach
  void registerUser(@Autowired RestTestClient restClient) {
    RegistrationDto registrationDto =
        new RegistrationDto(EXISTING_USERNAME, EXISTING_PASSWORD, EXISTING_EMAIL);
    registrationResponse =
        restClient
            .post()
            .uri(BASE_URL + port + REGISTER_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(registrationDto)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(UserJwtDto.class)
            .getResponseBody();
  }

  @Test
  @DisplayName("updateUser() should update user when given valid username")
  void updateUserShouldUpdateUsernameWhenValidUsername(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateUserDto updateUserDto = new UpdateUserDto(NEW_USERNAME, EXISTING_EMAIL);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(updateUserDto)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .json("{\"username\":\"" + NEW_USERNAME + "\"}");
  }

  @Test
  @DisplayName("updateUser() should update email when given valid email")
  void updateUserShouldUpdateEmailWhenValidEmail(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateUserDto updateUserDto = new UpdateUserDto(EXISTING_USERNAME, NEW_EMAIL);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(updateUserDto)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .json("{\"email\":\"" + NEW_EMAIL + "\"}");
  }

  @Test
  @DisplayName("updateUser() should throw when username is invalid")
  void updateUserShouldThrowWhenInvalidUsername(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateUserDto updateUserDto = new UpdateUserDto(INVALID_USERNAME, EXISTING_EMAIL);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(updateUserDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\""
                + INVALID_USERNAME_MESSAGE
                + "\", \"httpStatus\": "
                + HttpStatus.BAD_REQUEST.value()
                + "}");
  }

  @Test
  @DisplayName("updateUser() should throw when email is invalid")
  void updateUserShouldThrowWhenInvalidEmail(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateUserDto updateUserDto = new UpdateUserDto(EXISTING_USERNAME, INVALID_EMAIL);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(updateUserDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\""
                + INVALID_EMAIL_MESSAGE
                + "\", \"httpStatus\": "
                + HttpStatus.BAD_REQUEST.value()
                + "}");
  }

  @Test
  @DisplayName("updateUser() should throw when username exists")
  void updateUserShouldThrowWhenUsernameExists(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto secondRegistrationDto =
        new RegistrationDto(NEW_USERNAME, EXISTING_PASSWORD, NEW_EMAIL);
    UpdateUserDto updateUserDto = new UpdateUserDto(NEW_USERNAME, EXISTING_EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(secondRegistrationDto)
        .exchange()
        .expectStatus()
        .isCreated()
        .returnResult(UserJwtDto.class)
        .getResponseBody();

    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(updateUserDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\""
                + "Username '"
                + NEW_USERNAME
                + "' already exists. Please choose a different username."
                + "\", \"httpStatus\": "
                + HttpStatus.BAD_REQUEST.value()
                + "}");
  }

  @Test
  @DisplayName("updateUser() should throw when email exists")
  void updateUserShouldThrowWhenEmailExists(@Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto secondRegistrationDto =
        new RegistrationDto(NEW_USERNAME, EXISTING_PASSWORD, NEW_EMAIL);
    UpdateUserDto updateUserDto = new UpdateUserDto(EXISTING_USERNAME, NEW_EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + REGISTER_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(secondRegistrationDto)
        .exchange()
        .expectStatus()
        .isCreated()
        .returnResult(UserJwtDto.class)
        .getResponseBody();

    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(updateUserDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\""
                + "Email address '"
                + NEW_EMAIL
                + "' already exists. Please choose a different email address."
                + "\", \"httpStatus\": "
                + HttpStatus.BAD_REQUEST.value()
                + "}");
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

  @Test
  @DisplayName("updateRole() updates successfully when calling user has ADMIN role")
  void updateRoleSuccessfulWhenCallingUserIsAdmin(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.getValue());
    RegistrationDto secondRegistrationDto =
        new RegistrationDto(NEW_USERNAME, EXISTING_PASSWORD, NEW_EMAIL);
    User adminUser =
        new User()
            .setExternalId(UUID.randomUUID())
            .setUsername(EXISTING_USERNAME)
            .setEmail(EXISTING_EMAIL)
            .setRole(Role.ADMIN);

    String adminToken = tokenService.generateToken(adminUser);

    // Act & Assert
    UserJwtDto userToUpdate =
        restClient
            .post()
            .uri(BASE_URL + port + REGISTER_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .body(secondRegistrationDto)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(UserJwtDto.class)
            .getResponseBody();

    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + userToUpdate.id().toString() + "/role")
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + adminToken)
        .body(dto)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .json(
            "{\"message\":\""
                + ROLE_UPDATE_SUCCESSFUL_MESSAGE
                + "\", \"httpStatus\":"
                + HttpStatus.OK.value()
                + "}");
  }

  @Test
  @DisplayName("updateRole() throws when calling user does not have ADMIN role")
  void updateRoleThrowsWhenCallingUserIsNotAdmin(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.getValue());

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + UUID.randomUUID() + "/role")
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(dto)
        .exchange()
        .expectStatus()
        .isForbidden()
        .expectBody()
        .json(
            "{\"message\":\""
                + UPDATE_ROLES_MESSAGE
                + "\", \"httpStatus\":"
                + HttpStatus.FORBIDDEN.value()
                + "}");
  }

  @Test
  @DisplayName("updateRole() throws when DTO is not ADMIN or PLAYER")
  void updateRoleThrowsWhenInvalidDto(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto("NOT_A_ROLE");

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + UUID.randomUUID() + "/role")
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(dto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\""
                + INVALID_ROLE_MESSAGE
                + "\", \"httpStatus\":"
                + HttpStatus.BAD_REQUEST.value()
                + "}");
  }

  @Test
  @DisplayName("updateRole() throws when not authenticated")
  void updateRoleThrowsWhenNotAuthenticated(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.getValue());

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + UUID.randomUUID() + "/role")
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + "NO_TOKEN")
        .body(dto)
        .exchange()
        .expectStatus()
        .isUnauthorized()
        .expectBody()
        .json(
            "{\"message\":\""
                + NO_AUTH_MESSAGE
                + "\", \"httpStatus\":"
                + HttpStatus.UNAUTHORIZED.value()
                + "}");
  }

  @Test
  @DisplayName("updateRole() should throw when given null DTO")
  void updateRoleShouldThrowWhenDtoIsNull(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(null);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + UUID.randomUUID() + "/role")
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + registrationResponse.token())
        .body(dto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json(
            "{\"message\":\""
                + EMPTY_ROLE_MESSAGE
                + "\", \"httpStatus\":"
                + HttpStatus.BAD_REQUEST.value()
                + "}");
  }
}
