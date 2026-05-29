package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.service.UserFacade;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping(value = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {

  private UserService userService;
  private UserFacade userFacade;

  public UserController(UserService userService, UserFacade userFacade) {
    this.userService = userService;
    this.userFacade = userFacade;
  }

  @PostMapping()
  public ResponseEntity<GuitarTechApiMessage> createNewUser(
      @Valid @RequestBody RegistrationDto dto) {
    GuitarTechApiMessage registrationStatus = userFacade.initiateRegistration(dto);

    return ResponseEntity.status(registrationStatus.getHttpStatus()).body(registrationStatus);
  }

  @PutMapping
  public ResponseEntity<UpdatedUserResponseDto> updateUser(
      @Valid @RequestBody UpdateUserDto dto, Authentication authentication) {
    UpdatedUserResponseDto updatedUser = userService.updateUsername(authentication, dto);

    return ResponseEntity.status(HttpStatus.OK).body(updatedUser);
  }

  // TODO: /{userId}/roles/{roleId}
  @PutMapping("/{userId}/role")
  public ResponseEntity<GuitarTechApiMessage> updateRole(
      @Valid @RequestBody UpdateRoleDto dto,
      Authentication authentication,
      @PathVariable Long userId) {
    GuitarTechApiMessage apiMessage = userService.updateRole(userId, dto, authentication);

    return ResponseEntity.status(apiMessage.getHttpStatus()).body(apiMessage);
  }

  @PutMapping("/{userId}/password")
  public ResponseEntity<GuitarTechApiMessage> updatePassword(
      @Valid @RequestBody PasswordDto passwordDto,
      Authentication authentication,
      @PathVariable String userId) {
    GuitarTechApiMessage apiMessage =
        userFacade.updatePassword(userId, authentication, passwordDto);

    return ResponseEntity.status(apiMessage.getHttpStatus()).body(apiMessage);
  }

  // get all roles, add new role, etc.

}
