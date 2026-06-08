package tech.guitar.auth.service;

import java.util.UUID;

import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;

public interface PasswordService {
  Password savePassword(Password password);

  void deletePasswordByUser(User user);

  boolean checkPasswordMatchesDto(UUID userId, String password);

  void updatePassword(UUID userId, PasswordDto passwordDto);
}
