package tech.guitar.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.dto.VerificationCodeDto;
import tech.guitar.auth.service.TokenFacade;

@RestController
@RequestMapping("/tokens")
public class TokenController {
  private TokenFacade tokenFacade;

  public TokenController(TokenFacade tokenFacade) {
    this.tokenFacade = tokenFacade;
  }

  // TODO: @DeleteMapping() -> logout -> invalidateToken

  @PostMapping()
  public ResponseEntity<UserJwtDto> loginExistingUser(@Valid @RequestBody LoginDto dto) {
    UserJwtDto userJwtDto = tokenFacade.login(dto);

    return ResponseEntity.status(HttpStatus.OK).body(userJwtDto);
  }

  @PostMapping("/verifications")
  public ResponseEntity<UserJwtDto> loginNewUser(@Valid @RequestBody VerificationCodeDto dto) {
    UserJwtDto userJwtDto = tokenFacade.completeRegistration(dto);

    return ResponseEntity.status(HttpStatus.CREATED).body(userJwtDto);
  }
}
