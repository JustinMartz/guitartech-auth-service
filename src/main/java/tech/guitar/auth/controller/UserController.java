package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.dto.UpdateRoleDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping(value = "/api/users", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {

  private UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PutMapping
  public ResponseEntity<UpdatedUserResponseDto> updateUser(
      @Valid @RequestBody UpdateUserDto dto, Authentication authentication) {
    UpdatedUserResponseDto updatedUser = userService.updateUser(authentication, dto);

    return ResponseEntity.status(HttpStatus.OK).body(updatedUser);
  }

  @PutMapping("/{userId}/role")
  public ResponseEntity<GuitarTechApiMessage> updateRole(
      @Valid @RequestBody UpdateRoleDto dto,
      Authentication authentication,
      @PathVariable String username) {
    GuitarTechApiMessage apiMessage = userService.updateRole(username, dto, authentication);

    return ResponseEntity.status(apiMessage.getHttpStatus()).body(apiMessage);
  }
}
