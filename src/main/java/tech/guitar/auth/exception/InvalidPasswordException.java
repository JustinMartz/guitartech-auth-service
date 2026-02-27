package tech.guitar.auth.exception;

public class InvalidPasswordException extends RuntimeException {
  private static final String EXCEPTION_MESSAGE =
      "Invalid password.";

  public InvalidPasswordException() {
    super(EXCEPTION_MESSAGE);
  }
}
