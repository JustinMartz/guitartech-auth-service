package tech.guitar.auth.controller;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.dto.UpdatedUserResponseDto;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.service.TokenService;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

  @Autowired private UserService userService;

  @Autowired private TokenService tokenService;

  @PutMapping
  public ResponseEntity<UpdatedUserResponseDto> updateUser(
      @Valid @RequestBody UpdateUserDto dto,
      HttpServletRequest request,
      Authentication authentication) {

    UUID authenticatedUserId = extractUserIdFromToken(request);

    User user = userService.updateUser(authenticatedUserId, dto);
    UpdatedUserResponseDto response = UserMapper.toUpdatedUserResponse(user);

    return ResponseEntity.ok(response);
  }

  private UUID extractUserIdFromToken(HttpServletRequest request) {
    String token = getJwtFromRequest(request);
    if (token == null) {
      return null;
    }

    Claims claims = tokenService.parseToken(token);
    return UUID.fromString(claims.getSubject());
  }

  private String extractRoleFromToken(HttpServletRequest request) {
    String token = getJwtFromRequest(request);
    if (token == null) {
      return null;
    }

    Claims claims = tokenService.parseToken(token);
    return (String) claims.get("role");
  }

  private String getJwtFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader("Authorization");
    if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
      return bearerToken.substring(7);
    }
    return null;
  }
}
