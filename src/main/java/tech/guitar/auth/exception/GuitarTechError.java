package tech.guitar.auth.exception;

import org.springframework.http.HttpStatus;

public class GuitarTechError {
  private String error;

  private HttpStatus httpStatus;

  public GuitarTechError(String error, HttpStatus httpStatus) {
    this.error = error;
    this.httpStatus = httpStatus;
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }

  public int getHttpStatus() {
    return httpStatus.value();
  }

  public void setHttpStatus(HttpStatus httpStatus) {
    this.httpStatus = httpStatus;
  }
}
