package tech.guitar.auth.service;

import java.time.Instant;
import java.util.Set;
import org.springframework.stereotype.Component;
import tech.guitar.auth.domain.Role;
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
  private static final String DEFAULT_ROLE = "PLAYER";

  private final UserService userService;
  private final TokenService tokenService;
  private final PasswordService passwordService;
  private final VerificationService verificationService;
  private final RoleService roleService;

  public TokenFacade(
      UserService userService,
      TokenService tokenService,
      PasswordService passwordService,
      VerificationService verificationService,
      RoleService roleService) {
    this.userService = userService;
    this.tokenService = tokenService;
    this.passwordService = passwordService;
    this.verificationService = verificationService;
    this.roleService = roleService;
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
        Role defaultRole = roleService.getRoleByName(DEFAULT_ROLE);
        user = user.withAssignedRoles(Set.of(defaultRole));
        // TODO: set is registered here, make a generic saveUser() method in service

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
