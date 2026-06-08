package tech.guitar.auth.exception;

public class InvalidRoleException extends RuntimeException {
    public InvalidRoleException(String invalidRole) {
        super(String.format("Invalid role: %s", invalidRole));
    }
}
