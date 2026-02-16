package tech.guitar.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import tech.guitar.auth.enums.Role;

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

  @Column(name = "role", nullable = false)
  @Enumerated(EnumType.STRING)
  private Role role;

  @Column(name = "is_paid_user", nullable = false)
  private boolean isPaidUser;

  @CreationTimestamp
  @Column(
      name = "created_on",
      insertable = false,
      updatable = false,
      nullable = false,
      columnDefinition =
          "TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL")
  private Instant createdOn;

  @UpdateTimestamp
  @Column(
      name = "updated_on",
      nullable = false,
      insertable = false,
      updatable = true,
      columnDefinition =
          "TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL")
  private Instant updatedOn;

  @Column(name = "deleted_on")
  private Instant deletedOn;

  public UserEntity() {}

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public UUID getExternalId() {
    return externalId;
  }

  public void setExternalId(UUID externalId) {
    this.externalId = externalId;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getRole() {
    return role.getValue();
  }

  public void setRole(Role role) {
    this.role = role;
  }

  public boolean isPaidUser() {
    return isPaidUser;
  }

  public void setPaidUser(boolean isPaidUser) {
    this.isPaidUser = isPaidUser;
  }

  public Instant getCreatedOn() {
    return createdOn;
  }

  public void setCreatedOn(Instant createdOn) {
    this.createdOn = createdOn;
  }

  public Instant getUpdatedOn() {
    return updatedOn;
  }

  public void setUpdatedOn(Instant updatedOn) {
    this.updatedOn = updatedOn;
  }

  public Instant getDeletedOn() {
    return deletedOn;
  }

  public void setDeletedOn(Instant deletedOn) {
    this.deletedOn = deletedOn;
  }
}
