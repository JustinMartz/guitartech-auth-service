package tech.guitar.auth.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.exception.InvalidPasswordException;
import tech.guitar.auth.mapper.PasswordMapper;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.PasswordRepository;

@Service
public class PasswordServiceImpl implements PasswordService {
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
    PasswordEntity savedPasswordEntity = passwordRepository.save(passwordEntity);

    return PasswordMapper.toDomain(savedPasswordEntity);
  }

  @Override
  public void deletePasswordByUser(User user) {
    UserEntity userEntity = UserMapper.toEntity(user);
    passwordRepository.deleteByUser(userEntity);
  }

  @Override
  public boolean checkPasswordMatchesDto(UUID userId, String password) {
    Optional<PasswordEntity> passwordEntityOptional =
        passwordRepository.findByUserExternalId(userId);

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

  // TODO: take in Domain object
  @Override
  public void updatePassword(UUID userId, PasswordDto newPassword) {
    Optional<PasswordEntity> passwordEntityOptional =
        passwordRepository.findByUserExternalId(userId);

    if (passwordEntityOptional.isPresent()) {
      PasswordEntity passwordEntity = passwordEntityOptional.get();
      boolean passwordMatchesDto =
          passwordEncoder.matches(newPassword.password(), passwordEntity.getPasswordHash());
      if (passwordMatchesDto == false) {
        String dtoPasswordHash = passwordEncoder.encode(newPassword.password());
        passwordEntity.setPasswordHash(dtoPasswordHash);
        passwordRepository.save(passwordEntity);

        return;
      }
    }

    throw new InvalidPasswordException();
  }
}
