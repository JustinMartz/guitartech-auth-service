package tech.guitar.auth.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class User {
  private final Long id;
  private final UUID externalId;
  private final String username;
  private final String email;
  private final Set<Role> assignedRoles;
  private final boolean isRegistered;
  private final Instant registrationLockedOn;
  private final Instant deletedAt;

  private User(Builder builder) {
    this.id = builder.id;
    this.externalId = builder.externalId;
    this.username = builder.username;
    this.email = builder.email;
    this.assignedRoles = Collections.unmodifiableSet(builder.assignedRoles);
    this.isRegistered = builder.isRegistered;
    this.registrationLockedOn = builder.registrationLockedOn;
    this.deletedAt = builder.deletedAt;
  }

  public User withRegistrationConfirmed() {
    return new Builder(this).isRegistered(true).build();
  }

  public User withAssignedRoles(Set<Role> newRoles) {
    return new Builder(this).assignedRoles(newRoles).build();
  }

  public User withRegistrationLocked() {
    return new Builder(this).registrationLockedOn(Instant.now()).build();
  }

  public User withNewUsername(String username) {
    return new Builder(this).username(username).build();
  }

  public Long getId() {
    return id;
  }

  public UUID getExternalId() {
    return externalId;
  }

  public String getUsername() {
    return username;
  }

  public String getEmail() {
    return email;
  }

  public Set<Role> getAssignedRoles() {
    return assignedRoles;
  }

  public boolean isRegistered() {
    return isRegistered;
  }

  public Instant getRegistrationLockedOn() {
    return registrationLockedOn;
  }

  public Instant getDeletedAt() {
    return deletedAt;
  }

  public static Builder builder() {
    return new Builder();
  }

  public static class Builder {
    private Long id;
    private UUID externalId;
    private String username;
    private String email;
    private Set<Role> assignedRoles = new HashSet<>();
    private boolean isRegistered = false;
    private Instant registrationLockedOn;
    private Instant deletedAt;

    public Builder() {}

    public Builder(User user) {
      this.id = user.id;
      this.externalId = user.externalId;
      this.username = user.username;
      this.email = user.email;
      this.assignedRoles = new HashSet<>(user.assignedRoles);
      this.isRegistered = user.isRegistered;
      this.registrationLockedOn = user.registrationLockedOn;
      this.deletedAt = user.deletedAt;
    }

    public Builder id(Long id) {
      this.id = id;
      return this;
    }

    public Builder externalId(UUID externalId) {
      this.externalId = externalId;
      return this;
    }

    public Builder username(String username) {
      this.username = username;
      return this;
    }

    public Builder email(String email) {
      this.email = email;
      return this;
    }

    public Builder assignedRoles(Set<Role> assignedRoles) {
      this.assignedRoles = assignedRoles;
      return this;
    }

    public Builder isRegistered(boolean isRegistered) {
      this.isRegistered = isRegistered;
      return this;
    }

    public Builder registrationLockedOn(Instant lockTime) {
      this.registrationLockedOn = lockTime;
      return this;
    }

    public Builder deletedAt(Instant deletedAt) {
      this.deletedAt = deletedAt;
      return this;
    }

    public User build() {
      // Put your domain validation invariants here!
      if (username == null || username.isBlank())
        throw new IllegalStateException("Username is mandatory");
      if (email == null || email.isBlank()) throw new IllegalStateException("Email is mandatory");
      return new User(this);
    }
  }
}
