package tech.guitar.auth.exception;

public class InvalidPasswordException extends Exception {
    private static final String EXCEPTION_MESSAGE = "Invalid password. Password must be at least 8 characters.";

    public InvalidPasswordException() {
        super(EXCEPTION_MESSAGE);
    }
}
