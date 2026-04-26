package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.dto.VerificationCodeDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.service.RegistrationFacade;

@RestController
@RequestMapping(value = "/api/registration", produces = MediaType.APPLICATION_JSON_VALUE)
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

  @PostMapping("/complete")
  public ResponseEntity<UserJwtDto> completeRegistration(
      @Valid @RequestBody VerificationCodeDto dto) {
    UserJwtDto userJwtDto = registrationFacade.completeRegistration(dto);

    return ResponseEntity.status(HttpStatus.CREATED).body(userJwtDto);
  }
}
