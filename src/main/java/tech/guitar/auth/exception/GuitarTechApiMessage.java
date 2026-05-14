package tech.guitar.auth.exception;

import org.springframework.http.HttpStatus;

public class GuitarTechApiMessage {
  private String message;

  private HttpStatus httpStatus;

  public GuitarTechApiMessage(String message, HttpStatus httpStatus) {
    this.message = message;
    this.httpStatus = httpStatus;
  }

  public String getMessage() {
    return message;
  }

  public GuitarTechApiMessage setMessage(String message) {
    this.message = message;
    return this;
  }

  public int getHttpStatus() {
    return httpStatus.value();
  }

  public GuitarTechApiMessage setHttpStatus(HttpStatus httpStatus) {
    this.httpStatus = httpStatus;
    return this;
  }

  @Override
  public String toString() {
    return String.format(
        "{\"message\":\"%s\",\"httpStatus\":%d}", this.message, this.httpStatus.value());
  }
}
