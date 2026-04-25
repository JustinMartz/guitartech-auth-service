package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.service.PasswordService;

@RestController
@RequestMapping(value = "/api/password", produces = MediaType.APPLICATION_JSON_VALUE)
public class PasswordController {
  private PasswordService passwordService;

  public PasswordController(PasswordService passwordService) {
    this.passwordService = passwordService;
  }

  @PutMapping()
  public ResponseEntity<GuitarTechApiMessage> updatePassword(
      @Valid @RequestBody PasswordDto passwordDto, Authentication authentication) {
    Long authenticatedUserId = Long.parseLong(authentication.getName());

    GuitarTechApiMessage apiMessage =
        passwordService.updatePassword(authenticatedUserId, passwordDto);

    return ResponseEntity.status(apiMessage.getHttpStatus()).body(apiMessage);
  }
}
