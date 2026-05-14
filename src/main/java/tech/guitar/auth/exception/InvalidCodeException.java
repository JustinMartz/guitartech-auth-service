package tech.guitar.auth.exception;

public class InvalidCodeException extends RuntimeException {
  private static final String INVALID_CODE_MESSAGE =
      "That verification code is invalid. Please try again.";

  public InvalidCodeException() {
    super(INVALID_CODE_MESSAGE);
  }
}
