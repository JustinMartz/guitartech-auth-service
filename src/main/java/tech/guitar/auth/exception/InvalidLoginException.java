package tech.guitar.auth.exception;

public class InvalidLoginException extends Exception {
    private static final String EXCEPTION_MESSAGE = "Invalid username or password. Please try again.";

    public InvalidLoginException() {
        super(EXCEPTION_MESSAGE);
    }
}
