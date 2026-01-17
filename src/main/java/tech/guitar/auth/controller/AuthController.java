package tech.guitar.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.LoginResponseDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.RegistrationResponseDto;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.service.TokenService;
import tech.guitar.auth.service.UserService;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponseDto> register(@Valid @RequestBody RegistrationDto dto)
            throws UsernameExistsException, EmailExistsException {
        User user = userService.registerUser(dto);
        String token = tokenService.generateToken(user);
        Instant expiresAt = tokenService.getTokenExpirationInstant();
        RegistrationResponseDto response = new RegistrationResponseDto(
                user.getExternalId(),
                user.getUsername(),
                token,
                expiresAt);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginDto dto) {
        User user = userService.login(dto);
        String token = tokenService.generateToken(user);
        LoginResponseDto response = new LoginResponseDto(
                user.getExternalId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                token);
        return ResponseEntity.ok(response);
    }
}
