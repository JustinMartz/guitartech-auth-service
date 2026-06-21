package tech.guitar.auth.exception;

public class RoleNotFoundException extends RuntimeException {
  private static final String EXCEPTION_MESSAGE = "Role not found.";

  public RoleNotFoundException() {
    super(EXCEPTION_MESSAGE);
  }
}
