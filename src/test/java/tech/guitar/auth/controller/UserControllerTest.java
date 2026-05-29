package tech.guitar.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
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
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.PasswordRepository;
import tech.guitar.auth.repository.UserRepository;
import tech.guitar.auth.service.TokenService;

@DisplayName("UserController")
@AutoConfigureRestTestClient
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class UserControllerTest extends AbstractIntegrationTest {
  private static final String BASE_URL = "http://localhost:";
  private static final String USERS_PATH = "/users";
  private static final String PASSWORD_PATH = "/password";
  private static final String VERIFICATIONS_PATH = "/verifications";

  private static final String EXISTING_USERNAME = "gary";
  private static final String EXISTING_PASSWORD = "Password#5000";
  private static final String EXISTING_EMAIL = "gary@google.com";

  private static final String NEW_USERNAME = "lawrence";
  private static final String NEW_EMAIL = "larry@google.com";
  private static final String NEW_PASSWORD = "Password#6000";

  private static final String INVALID_USERNAME = "ra";
  private static final String INVALID_EMAIL = "lawrence!google.com";
  private static final String INVALID_LENGTH_USERNAME = "a";
  private static final String INVALID_CHARACTERS_USERNAME = "/garytheslash/";
  private static final String INVALID_LENGTH_PASSWORD = "A$";
  private static final String INVALID_PASSWORD = "scoobertdoobert";

  private static final String NO_AUTH_MESSAGE =
      "Authentication required. Please verify your request is made with a valid Authentication"
          + " Bearer token.";
  private static final String INVALID_ROLE_MESSAGE = "Please provide a valid role.";
  private static final String UPDATE_ROLES_MESSAGE = "Only admins can update roles.";
  private static final String ROLE_UPDATE_SUCCESSFUL_MESSAGE = "Role updated successfully.";
  private static final String EMPTY_ROLE_MESSAGE = "'role' property cannot be empty.";
  private static final String VERIFICATION_CODE_SENT_MESSAGE = "Verification code sent via email.";
  private static final String INVALID_USERNAME_MESSAGE =
      "Username must be between 3 and 32 characters.";
  private static final String INVALID_PASSWORD_MESSAGE =
      "Password must contain at least one uppercase letter and one special character (!@#$%^&*),"
          + " and cannot have consecutive spaces.";
  private static final String PASSWORD_UPDATED_MESSAGE = "Password updated successfully.";

  @LocalServerPort int port;

  private UserJwtDto registrationResponse;

  @Autowired private UserRepository userRepository;
  @Autowired private PasswordRepository passwordRepository;
  @Autowired private TokenService tokenService;
  @Autowired private PasswordEncoder passwordEncoder;

  @BeforeEach
  void setup() {
    UserEntity existingUserEntity =
        new UserEntity()
            .setUsername(EXISTING_USERNAME)
            .setEmail(EXISTING_EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRole(Role.PLAYER)
            .setRegistered(true);
    UserEntity savedUserEntity = userRepository.save(existingUserEntity);

    String passwordHash = passwordEncoder.encode(EXISTING_PASSWORD);
    PasswordEntity existingPasswordEntity =
        new PasswordEntity().setUser(existingUserEntity).setPasswordHash(passwordHash);
    passwordRepository.save(existingPasswordEntity);

    User user = UserMapper.toDomain(savedUserEntity);
    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    registrationResponse = UserMapper.toUserJwt(user, token, expiresAt);
  }

  @AfterEach
  void tearDown() {
    passwordRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  @DisplayName("initiateRegistration() should return succesfully when given valid DTO")
  void initiateRegistrationWithValidDtoShouldReturnSuccessfully(
      @Autowired RestTestClient restClient) {
    // Arrange
    RegistrationDto dto = new RegistrationDto(NEW_USERNAME, NEW_PASSWORD, NEW_EMAIL);

    // Act
    RestTestClient.ResponseSpec spec =
        restClient
            .post()
            .uri(BASE_URL + port + USERS_PATH)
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
        new RegistrationDto(INVALID_LENGTH_USERNAME, NEW_PASSWORD, NEW_EMAIL);
    RegistrationDto invalidCharsDto =
        new RegistrationDto(INVALID_CHARACTERS_USERNAME, NEW_PASSWORD, NEW_EMAIL);
    RegistrationDto emptyUsernameDto = new RegistrationDto(null, NEW_PASSWORD, NEW_EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidLengthDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Username must be between 3 and 32 characters.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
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
        .uri(BASE_URL + port + USERS_PATH)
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
    RegistrationDto invalidEmailDto =
        new RegistrationDto(NEW_USERNAME, NEW_PASSWORD, INVALID_EMAIL);
    RegistrationDto emptyEmailDto = new RegistrationDto(NEW_USERNAME, NEW_PASSWORD, null);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidEmailDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Email address must be valid.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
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
        new RegistrationDto(NEW_USERNAME, INVALID_LENGTH_PASSWORD, NEW_EMAIL);
    RegistrationDto emptyPasswordDto = new RegistrationDto(NEW_USERNAME, null, NEW_EMAIL);

    // Act & Assert
    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(invalidLengthDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Password must be at least 12 characters.\",\"httpStatus\":400}");

    restClient
        .post()
        .uri(BASE_URL + port + USERS_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(emptyPasswordDto)
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .json("{\"message\":\"Password is required.\",\"httpStatus\":400}");
  }

  @Test
  @DisplayName("updateUsername() should update user when given valid username")
  void updateUsernameShouldUpdateUsernameWhenValidUsername(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateUserDto updateUserDto = new UpdateUserDto(NEW_USERNAME);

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
  @DisplayName("updateUsername() should throw when username is invalid")
  void updateUsernameShouldThrowWhenInvalidUsername(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateUserDto updateUserDto = new UpdateUserDto(INVALID_USERNAME);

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
  @DisplayName("updateUsername() should throw when username exists")
  void updateUsernameShouldThrowWhenUsernameExists(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateUserDto updateUserDto = new UpdateUserDto(NEW_USERNAME);

    UserEntity existingUserEntity =
        new UserEntity()
            .setUsername(NEW_USERNAME)
            .setEmail(NEW_EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRole(Role.PLAYER)
            .setRegistered(true);
    userRepository.save(existingUserEntity);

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
                + "Username '"
                + NEW_USERNAME
                + "' already exists. Please choose a different username."
                + "\", \"httpStatus\": "
                + HttpStatus.BAD_REQUEST.value()
                + "}");
  }

  @Test
  @DisplayName("updateRole() updates successfully when calling user has ADMIN role")
  void updateRoleSuccessfulWhenCallingUserIsAdmin(@Autowired RestTestClient restClient) {
    // Arrange
    UpdateRoleDto dto = new UpdateRoleDto(Role.ADMIN.getValue());
    UserEntity adminUserEntity =
        new UserEntity()
            .setExternalId(UUID.randomUUID())
            .setUsername(NEW_USERNAME)
            .setEmail(NEW_EMAIL)
            .setRole(Role.ADMIN)
            .setRegistered(true);
    UserEntity savedAdminEntity = userRepository.save(adminUserEntity);
    User adminUser = UserMapper.toDomain(savedAdminEntity);

    Long userId = userRepository.findByUsername(EXISTING_USERNAME).get().getId();

    String adminToken = tokenService.generateToken(adminUser);

    // Act & Assert

    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + userId + "/role")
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
    Long userId = userRepository.findByUsername(EXISTING_USERNAME).get().getId();

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + userId + "/role")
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
        .uri(BASE_URL + port + USERS_PATH + "/" + 1 + "/role")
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
        .uri(BASE_URL + port + USERS_PATH + "/" + 1 + "/role")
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

  @Test
  @DisplayName("updatePassword() should return successfully when valid password given")
  void updatePasswordShouldReturn200WhenValidPassword(@Autowired RestTestClient restClient) {
    // Arrange
    PasswordDto dto = new PasswordDto(NEW_PASSWORD);

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + "/" + registrationResponse.id() + PASSWORD_PATH)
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
    String userId = "/" + Long.toString(registrationResponse.id());

    // Act & Assert
    restClient
        .put()
        .uri(BASE_URL + port + USERS_PATH + userId + PASSWORD_PATH)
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
