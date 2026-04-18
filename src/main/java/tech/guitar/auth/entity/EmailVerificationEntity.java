package tech.guitar.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

@Entity(name = "EmailVerification")
@Table(name = "email_verification")
public class EmailVerificationEntity {
  @Id
  private String code;

  @NotBlank
  @Column(name = "user_email", nullable = false)
  private String userEmail;

  @Column(
      name = "expires_on",
      nullable = false,
      insertable = false,
      updatable = false,
      columnDefinition =
          "TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'  + INTERVAL '10"
              + " minutes') NOT NULL")
  private Instant expiresOn;

  public EmailVerificationEntity() {}

  public String getCode() {
    return code;
  }

  public EmailVerificationEntity setCode(String code) {
    this.code = code;
    return this;
  }

  public String getUserEmail() {
    return userEmail;
  }

  public EmailVerificationEntity setUserEmail(String userEmail) {
    this.userEmail = userEmail;
    return this;
  }

  public Instant getExpiresOn() {
    return expiresOn;
  }

  public EmailVerificationEntity setExpiresOn(Instant expiresOn) {
    this.expiresOn = expiresOn;
    return this;
  }

}
