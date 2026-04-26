package tech.guitar.auth.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import org.hibernate.annotations.UpdateTimestamp;

@Entity(name = "Password")
@Table(name = "password")
public class PasswordEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // @OneToOne(cascade = CascadeType.ALL)
  @OneToOne
  @JoinColumn(name = "id")
  private UserEntity user;

  @NotBlank @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @UpdateTimestamp
  @Column(
      name = "updated_at",
      nullable = false,
      insertable = false,
      updatable = true,
      columnDefinition =
          "TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL")
  private Instant updatedAt;

  public PasswordEntity() {}

  public Long getId() {
    return id;
  }

  public PasswordEntity setId(Long id) {
    this.id = id;
    return this;
  }

  public UserEntity getUser() {
    return user;
  }

  public PasswordEntity setUser(UserEntity user) {
    this.user = user;
    return this;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public PasswordEntity setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
    return this;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public PasswordEntity setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
    return this;
  }
}
