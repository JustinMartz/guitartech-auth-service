package tech.guitar.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionAdvice {
  @ExceptionHandler(InvalidLoginException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  ResponseEntity<GuitarTechError> handleInvalidLogin(InvalidLoginException e) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(new GuitarTechError(e.getMessage(), HttpStatus.UNAUTHORIZED));
  }

  @ExceptionHandler(UsernameExistsException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  ResponseEntity<GuitarTechError> handleUsernameExists(UsernameExistsException e) {
    return ResponseEntity.badRequest()
        .body(new GuitarTechError(e.getMessage(), HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(EmailExistsException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  ResponseEntity<GuitarTechError> handleEmailExists(EmailExistsException e) {
    return ResponseEntity.badRequest()
        .body(new GuitarTechError(e.getMessage(), HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  ResponseEntity<GuitarTechError> handleValidationExceptions(MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getFieldError().getDefaultMessage();
    return ResponseEntity.badRequest().body(new GuitarTechError(message, HttpStatus.BAD_REQUEST));
  }

  @ExceptionHandler(AccessDeniedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  ResponseEntity<GuitarTechError> handleAccessDenied(AccessDeniedException e) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(new GuitarTechError(e.getMessage(), HttpStatus.FORBIDDEN));
  }
}
