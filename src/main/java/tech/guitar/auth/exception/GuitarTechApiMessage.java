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

  public void setMessage(String message) {
    this.message = message;
  }

  public int getHttpStatus() {
    return httpStatus.value();
  }

  public void setHttpStatus(HttpStatus httpStatus) {
    this.httpStatus = httpStatus;
  }

  @Override
  public String toString() {
    return String.format(
        "{\"message\":\"%s\",\"httpStatus\":%d}", this.message, this.httpStatus.value());
  }
}
