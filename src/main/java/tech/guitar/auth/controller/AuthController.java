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
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.service.TokenService;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private static final String VERIFICATION_CODE_SENT_MESSAGE = "Verification code sent via email.";
  private static final String VERIFICATION_CODE_ERROR_MESSAGE =
      "Something went wrong when trying to send the verificaiton code via email. Please try again"
          + " later.";

  private UserService userService;
  private TokenService tokenService;

  public AuthController(UserService userService, TokenService tokenService) {
    this.userService = userService;
    this.tokenService = tokenService;
  }

  @PostMapping("/initiate-registration")
  public ResponseEntity<GuitarTechApiMessage> initateRegistration(
      @Valid @RequestBody RegistrationDto dto) {
    boolean verificationCodeIsSent = userService.initiateRegistration(dto);

    if (verificationCodeIsSent) {
      return ResponseEntity.ok()
          .body(new GuitarTechApiMessage(VERIFICATION_CODE_SENT_MESSAGE, HttpStatus.OK));
    } else {
      return ResponseEntity.internalServerError()
          .body(
              new GuitarTechApiMessage(
                  VERIFICATION_CODE_ERROR_MESSAGE, HttpStatus.INTERNAL_SERVER_ERROR));
    }
  }

  @PostMapping("/register")
  public ResponseEntity<UserJwtDto> register(@Valid @RequestBody RegistrationDto dto) {
    User user = userService.registerUser(dto);
    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    UserJwtDto response = UserMapper.toUserJwt(user, token, expiresAt);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  // TODO: verification endpoints
  // /initiate-registration
  // /validate-verification-code
  // /resend-verification-code

  @PostMapping("/login")
  public ResponseEntity<UserJwtDto> login(@Valid @RequestBody LoginDto dto) {
    User user = userService.login(dto);
    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    UserJwtDto response = UserMapper.toUserJwt(user, token, expiresAt);

    return ResponseEntity.ok(response);
  }
}
