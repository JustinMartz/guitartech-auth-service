package tech.guitar.auth.domain;

import java.time.Instant;
import java.util.UUID;
import tech.guitar.auth.enums.Role;

public class User {
  private Long id;
  private UUID externalId;
  private String username;
  private String email;
  private Role role;
  private boolean isPaidUser;
  private boolean isRegistered;
  private Instant registrationLockedOn;
  private Instant deletedAt;

  public User() {}

  public Long getId() {
    return id;
  }

  public User setId(Long id) {
    this.id = id;
    return this;
  }

  public UUID getExternalId() {
    return externalId;
  }

  public User setExternalId(UUID externalId) {
    this.externalId = externalId;
    return this;
  }

  public String getUsername() {
    return username;
  }

  public User setUsername(String username) {
    this.username = username;
    return this;
  }

  public String getEmail() {
    return email;
  }

  public User setEmail(String email) {
    this.email = email;
    return this;
  }

  public Role getRole() {
    return role;
  }

  public User setRole(Role role) {
    this.role = role;
    return this;
  }

  public boolean isPaidUser() {
    return isPaidUser;
  }

  public User setPaidUser(boolean isPaidUser) {
    this.isPaidUser = isPaidUser;
    return this;
  }

  public boolean isRegistered() {
    return isRegistered;
  }

  public User setRegistered(boolean isRegistered) {
    this.isRegistered = isRegistered;
    return this;
  }

  public Instant getRegistrationLockedOn() {
    return registrationLockedOn;
  }

  public void setRegistrationLockedOn(Instant registrationLockedOn) {
    this.registrationLockedOn = registrationLockedOn;
  }

  public Instant getDeletedAt() {
    return deletedAt;
  }

  public User setDeletedAt(Instant deletedAt) {
    this.deletedAt = deletedAt;
    return this;
  }
}
