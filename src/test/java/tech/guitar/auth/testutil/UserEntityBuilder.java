package tech.guitar.auth.testutil;

import java.util.UUID;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.enums.Role;

/**
 * Fluent builder for UserEntity test data. Provides sensible defaults to minimize test setup
 * code.
 */
public class UserEntityBuilder {
  private Long id;
  private UUID externalId;
  private String username;
  private String passwordHash = "$2a$12$test.hash.only.for.testing";
  private String email;
  private Role role = Role.PLAYER;
  private boolean isPaidUser = false;

  private UserEntityBuilder() {
    // Generate unique defaults for each instance
    this.externalId = UUID.randomUUID();
    long nanoTime = System.nanoTime();
    this.username = "testuser_" + nanoTime;
    this.email = "test_" + nanoTime + "@example.com";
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

  public UserEntityBuilder withPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
    return this;
  }

  public UserEntityBuilder withEmail(String email) {
    this.email = email;
    return this;
  }

  public UserEntityBuilder withRole(Role role) {
    this.role = role;
    return this;
  }

  public UserEntityBuilder asPaidUser() {
    this.isPaidUser = true;
    return this;
  }

  public UserEntityBuilder asFreeUser() {
    this.isPaidUser = false;
    return this;
  }

  public UserEntity build() {
    UserEntity user = new UserEntity();
    user.setId(id);
    user.setExternalId(externalId);
    user.setUsername(username);
    user.setPasswordHash(passwordHash);
    user.setEmail(email);
    user.setRole(role.getValue());
    user.setPaidUser(isPaidUser);
    return user;
  }

  /**
   * Convenience method to create unique users in a loop.
   */
  public UserEntityBuilder withUniqueUsername(int suffix) {
    this.username = "user" + suffix;
    this.email = "user" + suffix + "@example.com";
    return this;
  }
}
