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
import tech.guitar.auth.service.LoginFacade;

@RestController
@RequestMapping("/api")
public class LoginController {
  private LoginFacade loginFacade;

  public LoginController(LoginFacade loginFacade) {
    this.loginFacade = loginFacade;
  }

  @PostMapping("/login")
  public ResponseEntity<UserJwtDto> login(@Valid @RequestBody LoginDto dto) {
    UserJwtDto userJwtDto = loginFacade.login(dto);

    return ResponseEntity.status(HttpStatus.OK).body(userJwtDto);
  }
}
