package tech.guitar.auth.service;

import tech.guitar.auth.dto.PasswordDto;

public interface PasswordService {

  void createPassword(Long userId, PasswordDto passwordDto);

  void updatePassword(Long userId, PasswordDto passwordDto);

  boolean readPassword(Long userId, PasswordDto passwordDto);
}
