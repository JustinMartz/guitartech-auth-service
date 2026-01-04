package tech.guitar.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.entity.UserEntity;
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
    public UserEntity registerUser(RegistrationDto dto) {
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
        return userRepository.save(user);
    }
}
