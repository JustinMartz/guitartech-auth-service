package tech.guitar.auth.service;

import tech.guitar.auth.domain.User;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.UsernameExistsException;

public interface UserService {
  boolean checkUsernameExists(String username);

  void deleteUser(User user);

  User getUserById(Long userId);

  User getUserByUsername(String username);

  User lockRegistrationForUser(User user);

  User saveUnregisteredUser(User user) throws UsernameExistsException, EmailExistsException;

  User updateUsername(User user);

  User updateUserRoles(User user);

  User getUserByEmailAddress(String emailAddress);

  User saveRegisteredUser(User user);
}
