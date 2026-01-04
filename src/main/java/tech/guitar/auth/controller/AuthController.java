package tech.guitar.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.UserResponseDto;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody RegistrationDto dto) {
        UserEntity user = userService.registerUser(dto);
        UserResponseDto response = new UserResponseDto(
            user.getExternalId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

