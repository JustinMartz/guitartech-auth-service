package tech.guitar.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionAdvice {
  private static final String GENERAL_EXCEPTION_MESSAGE = "An internal server error occurred.";

  @ExceptionHandler(InvalidLoginException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  ResponseEntity<GuitarTechApiMessage> handleInvalidLogin(InvalidLoginException e) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.UNAUTHORIZED));
  }

  @ExceptionHandler(UsernameExistsException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  ResponseEntity<GuitarTechApiMessage> handleUsernameExists(UsernameExistsException e) {
    return ResponseEntity.badRequest()
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(EmailExistsException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  ResponseEntity<GuitarTechApiMessage> handleEmailExists(EmailExistsException e) {
    return ResponseEntity.badRequest()
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  ResponseEntity<GuitarTechApiMessage> handleValidationExceptions(
      MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getFieldError().getDefaultMessage();
    return ResponseEntity.badRequest()
        .body(new GuitarTechApiMessage(message, HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(AccessDeniedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  ResponseEntity<GuitarTechApiMessage> handleAccessDenied(AccessDeniedException e) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.FORBIDDEN));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  ResponseEntity<GuitarTechApiMessage> handleHttpMessageNotReadable(
      HttpMessageNotReadableException e) {
    Throwable cause = e.getCause();
    if (cause != null && cause.getClass().getSimpleName().equals("UnrecognizedPropertyException")) {
      String propertyName = extractPropertyName(cause);
      String message =
          String.format(
              "Unknown property '%s' in request body.",
              propertyName != null ? propertyName : "unknown");
      return ResponseEntity.badRequest()
          .body(new GuitarTechApiMessage(message, HttpStatus.BAD_REQUEST));
    }
    return ResponseEntity.badRequest()
        .body(new GuitarTechApiMessage("Invalid request body format.", HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(EmailSendException.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  ResponseEntity<GuitarTechApiMessage> handleMailException(EmailSendException e) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
  }

  @ExceptionHandler(InvalidCodeException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  ResponseEntity<GuitarTechApiMessage> handleInvalidCodeException(InvalidCodeException e) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.UNAUTHORIZED));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<GuitarTechApiMessage> handleGeneralException(Exception ex) {
    GuitarTechApiMessage message =
        new GuitarTechApiMessage(GENERAL_EXCEPTION_MESSAGE, HttpStatus.INTERNAL_SERVER_ERROR);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(message);
  }

  @ExceptionHandler(InvalidRoleException.class)
  public ResponseEntity<GuitarTechApiMessage> handleInvalidRoleException(InvalidRoleException e) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(RoleNotFoundException.class)
  public ResponseEntity<GuitarTechApiMessage> handleRoleNotFoundException(RoleNotFoundException e) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(new GuitarTechApiMessage(e.getMessage(), HttpStatus.NOT_FOUND));
  }

  private String extractPropertyName(Throwable exception) {
    try {
      java.lang.reflect.Method method = exception.getClass().getMethod("getPropertyName");
      return (String) method.invoke(exception);
    } catch (Exception ex) {
      return null;
    }
  }
}
