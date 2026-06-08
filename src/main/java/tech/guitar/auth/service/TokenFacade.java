package tech.guitar.auth.service;

import java.time.Instant;
import org.springframework.stereotype.Component;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.domain.VerificationCode;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.UserJwtDto;
import tech.guitar.auth.dto.VerificationCodeDto;
import tech.guitar.auth.exception.InvalidCodeException;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.mapper.UserMapper;

@Component
public class TokenFacade {
  private UserService userService;
  private TokenService tokenService;
  private PasswordService passwordService;
  private VerificationService verificationService;

  public TokenFacade(
      UserService userService,
      TokenService tokenService,
      PasswordService passwordService,
      VerificationService verificationService) {
    this.userService = userService;
    this.tokenService = tokenService;
    this.passwordService = passwordService;
    this.verificationService = verificationService;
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
        passwordService.checkPasswordMatchesDto(user.getExternalId(), dto.password());

    if (passwordMatchesDto == false) {
      throw new InvalidLoginException();
    }

    String token = tokenService.generateToken(user);
    Instant expiresAt = tokenService.getTokenExpirationInstant();
    UserJwtDto userJwtDto = UserMapper.toUserJwt(user, token, expiresAt);

    return userJwtDto;
  }

  public UserJwtDto completeRegistration(VerificationCodeDto dto) {
    VerificationCode code = new VerificationCode(dto.verificationCode());
    boolean isCodeValid = verificationService.validateCode(code);

    if (isCodeValid) {
      String userEmailAddress = verificationService.getEmailAddressByCode(code);
      User user = userService.getUserByEmailAddress(userEmailAddress);

      if (user == null) {
        verificationService.invalidateUnexpiredCodes(userEmailAddress);
        throw new InvalidCodeException();
      }

      if (user.isRegistered() == false) {
        // Add PLAYER role
        // 1. get PLAYER role
        // 2. add to User
        
        User registeredUser = userService.saveRegisteredUser(user);
        verificationService.invalidateUnexpiredCodes(userEmailAddress);

        String token = tokenService.generateToken(registeredUser);
        Instant expiresAt = tokenService.getTokenExpirationInstant();
        UserJwtDto response = UserMapper.toUserJwt(registeredUser, token, expiresAt);

        return response;
      } else {
        // User is already registered somehow...don't know
        // how we got here but we'll dismiss it
        throw new InvalidCodeException();
      }
    } else {
      throw new InvalidCodeException();
    }
  }
}
