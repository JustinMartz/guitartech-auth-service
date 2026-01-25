package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private static final String GRANTED_AUTHORITY_ROLE_ADMIN = "ROLE_ADMIN";
  private static final String ACCESS_DENIED_EXCEPTION_MESSAGE = "Only admins can update roles.";

  private UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PutMapping
  public ResponseEntity<UpdatedUserResponseDto> updateUser(
      @Valid @RequestBody UpdateUserDto dto, Authentication authentication) {

    UUID authenticatedUserId = UUID.fromString(authentication.getName());

    boolean isAdmin =
        authentication.getAuthorities().stream()
            .anyMatch(auth -> GRANTED_AUTHORITY_ROLE_ADMIN.equals(auth.getAuthority()));

    if (dto.role() != null && !isAdmin) {
      throw new AccessDeniedException(ACCESS_DENIED_EXCEPTION_MESSAGE);
    }

    User user = userService.updateUser(authenticatedUserId, dto);
    UpdatedUserResponseDto response = UserMapper.toUpdatedUserResponse(user);

    return ResponseEntity.ok(response);
  }

  @PutMapping("/password")
  public ResponseEntity<String> updatePassword(
      @Valid @RequestBody PasswordDto passwordDto, Authentication authentication) {
    UUID authenticatedUserId = UUID.fromString(authentication.getName());
    userService.updatePassword(authenticatedUserId, passwordDto);
    return ResponseEntity.ok("Password updated successfully.");
  }
}
