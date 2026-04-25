package tech.guitar.auth.service;

import tech.guitar.auth.domain.Password;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.PasswordDto;
import tech.guitar.auth.exception.GuitarTechApiMessage;

public interface PasswordService {
  Password savePassword(Password password);

  void deletePasswordByUser(User user);

  boolean checkPasswordMatchesDto(Long userId, String password);

  GuitarTechApiMessage updatePassword(Long userId, PasswordDto passwordDto);
}
