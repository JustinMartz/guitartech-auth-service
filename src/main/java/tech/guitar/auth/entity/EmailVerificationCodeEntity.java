package tech.guitar.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

@Entity(name = "EmailVerificationCode")
@Table(name = "email_verification_code")
public class EmailVerificationCodeEntity {
  @Id private String code;

  @NotBlank @Column(name = "user_email", nullable = false)
  private String userEmail;

  @Column(name = "is_invalid")
  private boolean isInvalid;

  // TODO: every instance of on -> at for timestamps
  @Column(
      name = "expires_on",
      nullable = false,
      insertable = false,
      updatable = false,
      columnDefinition =
          "TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'  + INTERVAL '10"
              + " minutes') NOT NULL")
  private Instant expiresOn;

  public EmailVerificationCodeEntity() {}

  public String getCode() {
    return code;
  }

  public EmailVerificationCodeEntity setCode(String code) {
    this.code = code;
    return this;
  }

  public String getUserEmail() {
    return userEmail;
  }

  public EmailVerificationCodeEntity setUserEmail(String userEmail) {
    this.userEmail = userEmail;
    return this;
  }

  public Instant getExpiresOn() {
    return expiresOn;
  }

  public EmailVerificationCodeEntity setExpiresOn(Instant expiresOn) {
    this.expiresOn = expiresOn;
    return this;
  }

  public boolean isInvalid() {
    return isInvalid;
  }

  public EmailVerificationCodeEntity setInvalid(boolean isInvalid) {
    this.isInvalid = isInvalid;
    return this;
  }
}
