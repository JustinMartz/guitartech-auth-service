package tech.guitar.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;
import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.entity.EntitlementEntity;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.EntitlementRepository;
import tech.guitar.auth.repository.RoleRepository;
import tech.guitar.auth.repository.UserRepository;
import tech.guitar.auth.service.TokenService;

@DisplayName("RoleController")
@AutoConfigureRestTestClient
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class RoleControllerTest extends AbstractIntegrationTest {
  private static final String BASE_PATH = "http://localhost:";
  private static final String ROLES_PATH = "/roles";
  private static final String ROLES_ID_PATH = "/roles/";
  private static final String ROLE_READ_ENTITLEMENT = "guitartech-auth-service.role.read";
  private static final String ADMIN_USERNAME = "gary";
  private static final String AMDIN_EMAIL = "gary@google.com";

  private UserJwtDto registrationResponse;

  @Autowired private UserRepository userRepository;
  @Autowired private RoleRepository roleRepository;
  @Autowired private EntitlementRepository entitlementRepository;
  @Autowired private TokenService tokenService;

  @LocalServerPort int port;

  @BeforeEach
  void setup() {
    EntitlementEntity entitlement1 =
        new EntitlementEntity(null, UUID.randomUUID().toString(), UUID.randomUUID().toString());
    EntitlementEntity entitlement2 =
        new EntitlementEntity(null, ROLE_READ_ENTITLEMENT, UUID.randomUUID().toString());
    List<EntitlementEntity> savedEntitlementEntities =
        entitlementRepository.saveAll(Set.of(entitlement1, entitlement2));

    RoleEntity role1 =
        new RoleEntity(
            null,
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            new HashSet<>(savedEntitlementEntities));
    RoleEntity role2 =
        new RoleEntity(
            null,
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            Set.of(savedEntitlementEntities.getFirst()));
    roleRepository.saveAll(Set.of(role1, role2));

    UserEntity existingUserEntity =
        new UserEntity()
            .setUsername(ADMIN_USERNAME)
            .setEmail(AMDIN_EMAIL)
            .setExternalId(UUID.randomUUID())
            .setRegistered(true)
            .setRoles(Set.of(role1, role2));
    UserEntity savedUserEntity = userRepository.save(existingUserEntity);
    User user = UserMapper.toDomain(savedUserEntity);
    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    registrationResponse = UserMapper.toUserJwt(user, token, expiresAt);
  }

  @AfterEach
  void tearDown() {
    userRepository.deleteAll();
    roleRepository.deleteAll();
    entitlementRepository.deleteAll();
  }

  @Test
  @DisplayName("getAllRoles() should return Role collection as hypermedia")
  void getAllRoles_ShouldReturnHalRoles(@Autowired RestTestClient restClient) {
    // Act
    RestTestClient.ResponseSpec spec =
        restClient
            .get()
            .uri(BASE_PATH + port + ROLES_PATH)
            .header("Authorization", "Bearer " + registrationResponse.token())
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(spec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.OK);
    assertThat(response.getExchangeResult().getResponseHeaders().getContentType())
        .isEqualTo(MediaType.valueOf("application/hal+json"));
  }

  @Test
  @DisplayName("getAllRoles() should return 403 when calling user not entitled")
  void getAllRoles_ShouldReturn403(@Autowired RestTestClient restClient) {
    // Arrange
    UserEntity unauthUserEntity =
        new UserEntity(ADMIN_USERNAME, AMDIN_EMAIL, UUID.randomUUID(), Set.of(), true);
    User user = UserMapper.toDomain(unauthUserEntity);
    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    UserJwtDto unauthRegistrationResponse = UserMapper.toUserJwt(user, token, expiresAt);

    // Act
    RestTestClient.ResponseSpec spec =
        restClient
            .get()
            .uri(BASE_PATH + port + ROLES_PATH)
            .header("Authorization", "Bearer " + unauthRegistrationResponse.token())
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(spec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.FORBIDDEN);
  }

  @Test
  @DisplayName("getRoleById() should return single Role as hypermedia")
  void getRoleById_ShouldReturn_Role(@Autowired RestTestClient restClient) {
    // Arrange
    List<RoleEntity> roleEntities = roleRepository.findAll();
    Long roleId = roleEntities.getFirst().getId();

    // Act
    RestTestClient.ResponseSpec spec =
        restClient
            .get()
            .uri(BASE_PATH + port + ROLES_ID_PATH + roleId)
            .header("Authorization", "Bearer " + registrationResponse.token())
            .exchange();

    RestTestClientResponse response = RestTestClientResponse.from(spec);

    // Assert
    assertThat(response).hasStatus(HttpStatus.OK);
  }
}
