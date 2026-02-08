package tech.guitar.auth.service;

import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.exception.InvalidLoginException;
import tech.guitar.auth.exception.UserNotFoundException;
import tech.guitar.auth.repository.PasswordRepository;

public class PasswordServiceImpl implements PasswordService {
  private PasswordEncoder passwordEncoder;

  private PasswordRepository passwordRepository;

  public PasswordServiceImpl(
      PasswordEncoder passwordEncoder, PasswordRepository passwordRepository) {
    this.passwordEncoder = passwordEncoder;
    this.passwordRepository = passwordRepository;
  }

  @Override
  public void updatePassword(Long userId, PasswordDto passwordDto) {
    PasswordEntity password = passwordRepository.findByUserId(userId);

    if (password == null) {
      throw new UserNotFoundException();
    }

    password.setPasswordHash(passwordEncoder.encode(passwordDto.password()));
    password.setUpdatedOn(Instant.now());
    passwordRepository.save(password);
  }

  @Override
  public void createPassword(Long userId, PasswordDto passwordDto) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'createPassword'");
  }

  @Override
  public boolean readPassword(Long userId, PasswordDto passwordDto) {
    PasswordEntity password = passwordRepository.findByUserId(userId);

    // if password doesn't exist then throw

    if (!passwordEncoder.matches(passwordDto.password(), password.getPasswordHash())) {
      throw new InvalidLoginException();
    }

    return true;
  }
}
