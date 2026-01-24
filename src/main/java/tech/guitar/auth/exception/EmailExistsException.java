package tech.guitar.auth.exception;

public class EmailExistsException extends RuntimeException {
  public EmailExistsException(String email) {
    super(
        String.format(
            "Email address '%s' already exists. Please choose a different email" + " address.",
            email));
  }
}
