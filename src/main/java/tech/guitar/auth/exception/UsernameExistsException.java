package tech.guitar.auth.exception;

public class UsernameExistsException extends RuntimeException {
  public UsernameExistsException(String username) {
    super(
        String.format(
            "Username '%s' already exists. Please choose a different username.", username));
  }
}
