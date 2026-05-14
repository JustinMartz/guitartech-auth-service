package tech.guitar.auth.service;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.GuitarTechApiMessage;
import tech.guitar.auth.exception.InvalidPasswordException;
import tech.guitar.auth.mapper.PasswordMapper;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.PasswordRepository;

@Service
public class PasswordServiceImpl implements PasswordService {
  private static final String PASSWORD_UPDATED_SUCCESS_MESSAGE = "Password updated successfully.";

  private PasswordRepository passwordRepository;
  private PasswordEncoder passwordEncoder;

  public PasswordServiceImpl(
      PasswordRepository passwordRepository, PasswordEncoder passwordEncoder) {
    this.passwordRepository = passwordRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public Password savePassword(Password password) {
    String passwordHash = passwordEncoder.encode(password.getPassword());
    PasswordEntity passwordEntity = PasswordMapper.toEntity(password);
    passwordEntity.setPasswordHash(passwordHash);

    try {
      PasswordEntity savedPasswordEntity = passwordRepository.save(passwordEntity);
      return PasswordMapper.toDomain(savedPasswordEntity);
    } catch (Exception e) {
      // TODO: Actual DB exception -> DatabaseException
      // throw new DatabaseException(e)
      System.out.println(e);
      return null;
    }
  }

  @Override
  public void deletePasswordByUser(User user) {
    UserEntity userEntity = UserMapper.toEntity(user);
    passwordRepository.deleteByUser(userEntity);
  }

  @Override
  public boolean checkPasswordMatchesDto(Long userId, String password) {
    Optional<PasswordEntity> passwordEntityOptional = passwordRepository.findByUserId(userId);

    if (passwordEntityOptional.isPresent()) {
      PasswordEntity passwordEntity = passwordEntityOptional.get();
      String existingPasswordHash = passwordEntity.getPasswordHash();
      boolean isPasswordMatch = passwordEncoder.matches(password, existingPasswordHash);

      if (isPasswordMatch) {
        return true;
      }
    }

    return false;
  }

  @Override
  public GuitarTechApiMessage updatePassword(Long userId, PasswordDto newPassword) {
    Optional<PasswordEntity> passwordEntityOptional = passwordRepository.findByUserId(userId);

    if (passwordEntityOptional.isPresent()) {
      PasswordEntity passwordEntity = passwordEntityOptional.get();
      boolean passwordMatchesDto =
          passwordEncoder.matches(newPassword.password(), passwordEntity.getPasswordHash());
      if (passwordMatchesDto == false) {
        String dtoPasswordHash = passwordEncoder.encode(newPassword.password());
        passwordEntity.setPasswordHash(dtoPasswordHash);
        passwordRepository.save(passwordEntity);

        return new GuitarTechApiMessage(PASSWORD_UPDATED_SUCCESS_MESSAGE, HttpStatus.OK);
      }
    }

    throw new InvalidPasswordException();
  }
}
