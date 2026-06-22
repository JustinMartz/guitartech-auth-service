package tech.guitar.auth.testutil;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import tech.guitar.auth.entity.RoleEntity;
import tech.guitar.auth.entity.UserEntity;

public class UserEntityBuilder {
  private Long id;
  private UUID externalId;
  private String username;
  private String email;
  private Set<RoleEntity> roles = new HashSet<>();

  private UserEntityBuilder() {
    this.externalId = UUID.randomUUID();
    long nanoTime = System.nanoTime();
    this.username = "testuser_" + nanoTime;
    this.email = "test_" + nanoTime + "@example.com";
    this.roles = new HashSet<>();
  }

  public static UserEntityBuilder aUser() {
    return new UserEntityBuilder();
  }

  public UserEntityBuilder withId(Long id) {
    this.id = id;
    return this;
  }

  public UserEntityBuilder withExternalId(UUID externalId) {
    this.externalId = externalId;
    return this;
  }

  public UserEntityBuilder withUsername(String username) {
    this.username = username;
    return this;
  }

  public UserEntityBuilder withEmail(String email) {
    this.email = email;
    return this;
  }

  public UserEntityBuilder withRole(RoleEntity role) {
    this.roles = Set.of(role);
    return this;
  }

  public UserEntity build() {
    UserEntity user = new UserEntity();
    user.setId(id);
    user.setExternalId(externalId);
    user.setUsername(username);
    user.setEmail(email);
    user.setRoles(roles);
    return user;
  }
}
