package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.LoginResponseDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.RegistrationResponseDto;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.service.TokenService;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private UserService userService;

  private TokenService tokenService;

  public AuthController(UserService userService, TokenService tokenService) {
    this.userService = userService;
    this.tokenService = tokenService;
  }

  @PostMapping("/register")
  public ResponseEntity<RegistrationResponseDto> register(@Valid @RequestBody RegistrationDto dto) {
    User user = userService.registerUser(dto);
    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    RegistrationResponseDto response =
        new RegistrationResponseDto(user.getExternalId(), user.getUsername(), token, expiresAt);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PostMapping("/login")
  public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginDto dto) {
    User user = userService.login(dto);
    String token = tokenService.generateToken(user);
    LoginResponseDto response = UserMapper.toLoginResponse(user, token);

    return ResponseEntity.ok(response);
  }
}
