package tech.guitar.auth.exception;

public class EmailSendException extends RuntimeException {
  private static final String VERIFICATION_CODE_ERROR_MESSAGE =
      "Something went wrong when trying to send the verificaiton code via email. Please try again"
          + " later.";

  public EmailSendException() {
    super(VERIFICATION_CODE_ERROR_MESSAGE);
  }
}
