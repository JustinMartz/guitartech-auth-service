package tech.guitar.auth.domain;

import java.util.Objects;
import tech.guitar.auth.dto.VerificationCodeDto;

public final class VerificationCode {
  private final String code;

  private VerificationCode(String code) {
    this.code = code;
  }

  public static VerificationCode fromDto(VerificationCodeDto dto) {
    return new VerificationCode(dto.verificationCode());
  }

  public String getCode() {
    return this.code;
  }

  @Override
  public int hashCode() {
    return Objects.hash(code);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof VerificationCode)) return false;
    VerificationCode other = (VerificationCode) obj;
    return Objects.equals(code, other.code);
  }
}
