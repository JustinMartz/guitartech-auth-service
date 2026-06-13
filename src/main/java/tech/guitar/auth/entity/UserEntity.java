package tech.guitar.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity(name = "User")
@Table(name = "auth_user")
@EntityListeners(AuditingEntityListener.class)
public class UserEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "external_id", unique = true, nullable = false)
  private UUID externalId;

  @NotBlank
  @Column(unique = true, nullable = false)
  private String username;

  @Email
  @Column(unique = true, nullable = true)
  private String email;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "user_role",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<RoleEntity> roles = new HashSet<>();

  @Column(name = "is_registered", nullable = false)
  private boolean isRegistered;

  @CreationTimestamp
  @Column(
      name = "created_at",
      insertable = false,
      updatable = false,
      nullable = false,
      columnDefinition =
          "TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL")
  private Instant createdAt;

  @UpdateTimestamp
  @Column(
      name = "updated_at",
      nullable = false,
      insertable = false,
      updatable = true,
      columnDefinition =
          "TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL")
  private Instant updatedAt;

  @Column(name = "deleted_at")
  private Instant deletedAt;

  @Column(name = "registration_locked_on")
  private Instant registrationLockedOn;

  public UserEntity() {}

  public UserEntity(
      String username, String email, UUID externalId, Set<RoleEntity> roles, boolean isRegistered) {
    this.username = username;
    this.email = email;
    this.externalId = externalId;
    this.roles = roles;
    this.isRegistered = isRegistered;
  }

  public void addRole(RoleEntity role) {
    this.roles.add(role);
  }

  public void removeRole(RoleEntity role) {
    this.roles.remove(role);
  }

  public Long getId() {
    return id;
  }

  public UserEntity setId(Long id) {
    this.id = id;
    return this;
  }

  public UUID getExternalId() {
    return externalId;
  }

  public UserEntity setExternalId(UUID externalId) {
    this.externalId = externalId;
    return this;
  }

  public String getUsername() {
    return username;
  }

  public UserEntity setUsername(String username) {
    this.username = username;
    return this;
  }

  public String getEmail() {
    return email;
  }

  public UserEntity setEmail(String email) {
    this.email = email;
    return this;
  }

  public Set<RoleEntity> getRoles() {
    return roles;
  }

  public UserEntity setRoles(Set<RoleEntity> roles) {
    this.roles = roles;
    return this;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public UserEntity setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
    return this;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public UserEntity setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
    return this;
  }

  public Instant getDeletedAt() {
    return deletedAt;
  }

  public UserEntity setDeletedAt(Instant deletedAt) {
    this.deletedAt = deletedAt;
    return this;
  }

  public boolean isRegistered() {
    return isRegistered;
  }

  public UserEntity setRegistered(boolean isRegistered) {
    this.isRegistered = isRegistered;
    return this;
  }

  public Instant getRegistrationLockedOn() {
    return registrationLockedOn;
  }

  public UserEntity setRegistrationLockedOn(Instant registrationLockedOn) {
    this.registrationLockedOn = registrationLockedOn;
    return this;
  }

  @Override
  public int hashCode() {
    return Objects.hash(externalId, username, email);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof UserEntity)) return false;
    UserEntity other = (UserEntity) obj;
    return Objects.equals(externalId, other.externalId)
        && Objects.equals(username, other.username)
        && Objects.equals(email, other.email);
  }
}
