package tech.guitar.auth.service;

import java.time.Instant;
import org.springframework.stereotype.Component;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.mapper.UserMapper;

@Component
public class LoginFacade {
  private UserService userService;
  private TokenService tokenService;
  private PasswordService passwordService;

  public LoginFacade(
      UserService userService, TokenService tokenService, PasswordService passwordService) {
    this.userService = userService;
    this.tokenService = tokenService;
    this.passwordService = passwordService;
  }

  public UserJwtDto login(LoginDto dto) {
    User user = userService.getUserByUsername(dto.username());

    if (user == null) {
      throw new InvalidLoginException();
    }

    if (user.getDeletedAt() != null) {
      throw new InvalidLoginException();
    }

    boolean passwordMatchesDto =
        passwordService.checkPasswordMatchesDto(user.getId(), dto.password());

    if (passwordMatchesDto == false) {
      throw new InvalidLoginException();
    }

    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    UserJwtDto userJwtDto = UserMapper.toUserJwt(user, token, expiresAt);

    return userJwtDto;
  }
}
