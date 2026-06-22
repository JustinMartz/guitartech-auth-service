package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateUsernameDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.service.UserFacade;

@RestController
@RequestMapping(value = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {
  private static final String USER_UPDATE_ENTITLEMENT =
      "hasAuthority('guitartech-auth-service.user.update')";

  private UserFacade userFacade;

  public UserController(UserFacade userFacade) {
    this.userFacade = userFacade;
  }

  @PostMapping()
  public ResponseEntity<GuitarTechApiMessage> createNewUser(
      @Valid @RequestBody RegistrationDto dto) {
    GuitarTechApiMessage registrationStatus = userFacade.initiateRegistration(dto);

    return ResponseEntity.status(registrationStatus.getHttpStatus()).body(registrationStatus);
  }

  @PreAuthorize(USER_UPDATE_ENTITLEMENT)
  @PutMapping("/me/username")
  public ResponseEntity<UpdatedUserResponseDto> updateUsername(
      @Valid @RequestBody UpdateUsernameDto dto, Authentication authentication) {
    UpdatedUserResponseDto updatedUser = userFacade.updateUsername(authentication, dto);

    return ResponseEntity.status(HttpStatus.OK).body(updatedUser);
  }

  @PreAuthorize(USER_UPDATE_ENTITLEMENT)
  @PutMapping("/me/password")
  public ResponseEntity<GuitarTechApiMessage> updatePassword(
      @Valid @RequestBody PasswordDto passwordDto, Authentication authentication) {
    userFacade.updatePassword(authentication, passwordDto);

    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}
