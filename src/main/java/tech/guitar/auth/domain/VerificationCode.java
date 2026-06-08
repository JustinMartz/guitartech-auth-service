package tech.guitar.auth.domain;

import java.util.Objects;

public final class VerificationCode {
  private final String code;
  private final String destination;

  public VerificationCode(String code) {
    this.code = code;
    this.destination = null;
  }
  
  public VerificationCode(String code, String destination) {
    this.code = code;
    this.destination = destination;
  }

  public String getCode() {
    return this.code;
  }

  public String getDestination() {
    return this.destination;
  }

  @Override
  public int hashCode() {
    return Objects.hash(code, destination);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (!(obj instanceof VerificationCode))
      return false;
    VerificationCode other = (VerificationCode) obj;
    return Objects.equals(code, other.code) && Objects.equals(destination, other.destination);
  }


}
