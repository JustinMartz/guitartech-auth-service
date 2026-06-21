package tech.guitar.auth.config;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tech.guitar.auth.entity.EntitlementEntity;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.repository.EntitlementRepository;
import tech.guitar.auth.repository.PasswordRepository;
import tech.guitar.auth.repository.RoleRepository;
import tech.guitar.auth.repository.UserRepository;

@Component
@Profile("dev")
public class DevEnvironmentInitializer implements CommandLineRunner {
  private static final String APP_GUITAR_CREATE_NAME = "guitartech-app-service.guitar.create";
  private static final String APP_GUITAR_CREATE_DESCRIPTION =
      "Allows creation of a new GuitarTech guitar.";
  private static final String AUTH_ROLE_CREATE_NAME = "guitartech-auth-service.role.create";
  private static final String AUTH_ROLE_CREATE_DESCRIPTION =
      "Allows creation of a new GuitarTech role.";
  private static final String ENTITLEMENT_ROLE_READ_NAME = "guitartech-auth-service.role.read";
  private static final String ENTITLEMENT_ROLE_READ_DESC = "Allows reading of roles.";
  private static final String AUTH_USER_UPDATE_NAME = "guitartech-auth-service.user.update";
  private static final String AUTH_USER_UPDATE_DESCRIPTION =
      "Allows a user to update username and email address.";
  private static final String ADMIN_ROLE_NAME = "ADMIN";
  private static final String ADMIN_ROLE_DESCRIPTION = "GuitarTech Admin";
  private static final String PLAYER_ROLE_NAME = "PLAYER";
  private static final String PLAYER_ROLE_DESCRIPTION = "GuitarTech Player";
  private static final String ADMIN_USERNAME = "justinadmin";
  private static final String PLAYER_USERNAME = "justinplayer";
  private static final String ADMIN_EMAIL = "bill@microsoft.com";
  private static final String PLAYER_EMAIL = "sergey@google.com";
  private static final String PASSWORD = "Megadude#13";

  private final EntitlementRepository entitlementRepository;
  private final RoleRepository roleRepository;
  private final UserRepository userRepository;
  private final PasswordRepository passwordRepository;
  private final PasswordEncoder passwordEncoder;

  public DevEnvironmentInitializer(
      EntitlementRepository entitlementRepository,
      RoleRepository roleRepository,
      UserRepository userRepository,
      PasswordRepository passwordRepository,
      PasswordEncoder passwordEncoder) {
    this.entitlementRepository = entitlementRepository;
    this.roleRepository = roleRepository;
    this.userRepository = userRepository;
    this.passwordRepository = passwordRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) throws Exception {
    System.out.println("🚀 [DEV PROFILE DETECTED] Checking default test data...");
    Set<EntitlementEntity> entitlements = new HashSet<>();
    Set<RoleEntity> roles = new HashSet<>();
    Set<UserEntity> users = new HashSet<>();

    if (entitlementRepository.count() == 0) {
      entitlements = createEntitlements();
      entitlementRepository.saveAll(entitlements);
      System.out.println("🚀 [DEV PROFILE DETECTED] Creating entitlements...");
    }

    if (roleRepository.count() == 0) {
      roles = createRoles(entitlements);
      roleRepository.saveAll(roles);
      System.out.println("🚀 [DEV PROFILE DETECTED] Creating roles...");
    }

    boolean areDefaultUsersMissing =
        userRepository.findByUsername(ADMIN_USERNAME).isEmpty()
            || userRepository.findByUsername(PLAYER_USERNAME).isEmpty();

    if (areDefaultUsersMissing) {
      users = createUsers(roles);
      Set<PasswordEntity> passwords = createPasswords(users);

      userRepository.deleteAll();
      passwordRepository.deleteAll();

      userRepository.saveAll(users);
      passwordRepository.saveAll(passwords);
      System.out.println("🚀 [DEV PROFILE DETECTED] Creating users...");
    }
  }

  private Set<EntitlementEntity> createEntitlements() {
    EntitlementEntity appEntitlementEntity =
        new EntitlementEntity(null, APP_GUITAR_CREATE_NAME, APP_GUITAR_CREATE_DESCRIPTION);
    EntitlementEntity authEntitlementEntity =
        new EntitlementEntity(null, AUTH_ROLE_CREATE_NAME, AUTH_ROLE_CREATE_DESCRIPTION);
    EntitlementEntity authUserUpdate =
        new EntitlementEntity(null, AUTH_USER_UPDATE_NAME, AUTH_USER_UPDATE_DESCRIPTION);
    EntitlementEntity roleRead =
        new EntitlementEntity(null, ENTITLEMENT_ROLE_READ_NAME, ENTITLEMENT_ROLE_READ_DESC);

    return Set.of(appEntitlementEntity, authEntitlementEntity, authUserUpdate, roleRead);
  }

  private Set<RoleEntity> createRoles(Set<EntitlementEntity> entitlements) {
    Set<String> playerEntitlements = Set.of(APP_GUITAR_CREATE_NAME, AUTH_USER_UPDATE_NAME);
    RoleEntity adminRoleEntity =
        new RoleEntity(null, ADMIN_ROLE_NAME, ADMIN_ROLE_DESCRIPTION, entitlements);
    RoleEntity playerRoleEntity =
        new RoleEntity(
            null,
            PLAYER_ROLE_NAME,
            PLAYER_ROLE_DESCRIPTION,
            entitlements.stream()
                .filter(e -> playerEntitlements.contains(e.getName()))
                .collect(Collectors.toSet()));

    return Set.of(adminRoleEntity, playerRoleEntity);
  }

  private Set<UserEntity> createUsers(Set<RoleEntity> roles) {
    RoleEntity adminRole =
        roles.stream().filter(r -> ADMIN_ROLE_NAME.equals(r.getName())).findFirst().orElse(null);
    UserEntity adminUserEntity =
        new UserEntity(ADMIN_USERNAME, ADMIN_EMAIL, UUID.randomUUID(), Set.of(adminRole), true);

    RoleEntity playerRole =
        roles.stream().filter(r -> PLAYER_ROLE_NAME.equals(r.getName())).findFirst().orElse(null);
    UserEntity playerUserEntity =
        new UserEntity(PLAYER_USERNAME, PLAYER_EMAIL, UUID.randomUUID(), Set.of(playerRole), true);

    return Set.of(adminUserEntity, playerUserEntity);
  }

  private Set<PasswordEntity> createPasswords(Set<UserEntity> users) {
    String passwordHash = passwordEncoder.encode(PASSWORD);
    PasswordEntity adminPasswordEntity =
        new PasswordEntity()
            .setPasswordHash(passwordHash)
            .setUser(
                users.stream()
                    .filter(u -> ADMIN_USERNAME.equals(u.getUsername()))
                    .findFirst()
                    .orElse(null));

    PasswordEntity playerPasswordEntity =
        new PasswordEntity()
            .setPasswordHash(passwordHash)
            .setUser(
                users.stream()
                    .filter(u -> PLAYER_USERNAME.equals(u.getUsername()))
                    .findFirst()
                    .orElse(null));

    return Set.of(adminPasswordEntity, playerPasswordEntity);
  }
}
