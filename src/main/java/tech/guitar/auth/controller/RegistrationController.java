package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.service.RegistrationFacade;

@RestController
@RequestMapping("/api/registration")
public class RegistrationController {
  private RegistrationFacade registrationFacade;

  public RegistrationController(RegistrationFacade registrationFacade) {
    this.registrationFacade = registrationFacade;
  }

  @PostMapping("/initiate")
  public ResponseEntity<GuitarTechApiMessage> initateRegistration(
      @Valid @RequestBody RegistrationDto dto) {
    GuitarTechApiMessage registrationStatus = registrationFacade.initiateRegistration(dto);

    return ResponseEntity.status(registrationStatus.getHttpStatus()).body(registrationStatus);
  }

  // /resend-code
  // 1. invalidate existing code
  // 2. registrationFacade.resendCode(dto.email()) ->
}
