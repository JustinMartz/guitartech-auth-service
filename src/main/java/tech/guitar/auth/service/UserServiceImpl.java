package tech.guitar.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.repository.UserRepository;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public User registerUser(RegistrationDto dto) {
        // Validate that username doesn't already exist
        if (userRepository.existsByUsername(dto.username())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Validate that email doesn't already exist
        if (userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create the entity from DTO
        UserEntity user = new UserEntity();
        user.setExternalId(UUID.randomUUID());
        user.setUsername(dto.username());
        user.setPasswordHash(passwordEncoder.encode(dto.password()));
        user.setEmail(dto.email());
        user.setRole("ADMIN");
        user.setCreatedOn(Instant.now());
        user.setUpdatedOn(Instant.now());

        // Save and return
        return UserMapper.toDomain(userRepository.save(user));
    }

    @Override
    public User login(LoginDto dto) {
        UserEntity user = findUserByUsernameOrEmail(dto.usernameOrEmail());

        if (user == null) {
            throw new IllegalArgumentException("Invalid username or email");
        }

        if (!passwordEncoder.matches(dto.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid password");
        }

        return UserMapper.toDomain(user);
    }

    @Override
    public User updateUser(UUID externalId, UpdateUserDto dto) {
        UserEntity user = findUserByExternalId(externalId);

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (dto.username() != null && !dto.username().equals(user.getUsername())) {
            if (userRepository.existsByUsername(dto.username())) {
                throw new IllegalArgumentException("Username already exists");
            }
            user.setUsername(dto.username());
        }

        if (dto.email() != null && !dto.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(dto.email())) {
                throw new IllegalArgumentException("Email already exists");
            }
            user.setEmail(dto.email());
        }

        if (dto.role() != null) {
            user.setRole(dto.role());
        }

        UserEntity updatedUser = userRepository.save(user);
        return UserMapper.toDomain(updatedUser);
    }

    private UserEntity findUserByUsernameOrEmail(String usernameOrEmail) {
        UserEntity user = userRepository.findByUsername(usernameOrEmail);
        if (user == null) {
            user = userRepository.findByEmail(usernameOrEmail);
        }
        return user;
    }

    private UserEntity findUserByExternalId(UUID externalId) {
        return userRepository.findByExternalId(externalId);
    }
}
