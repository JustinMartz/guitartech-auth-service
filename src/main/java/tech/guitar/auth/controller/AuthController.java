package tech.guitar.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.LoginDto;
import tech.guitar.auth.dto.LoginResponseDto;
import tech.guitar.auth.dto.RegistrationDto;
import tech.guitar.auth.dto.RegistrationResponseDto;
import tech.guitar.auth.exception.EmailExistsException;
import tech.guitar.auth.exception.UsernameExistsException;
import tech.guitar.auth.service.UserService;

import javax.crypto.SecretKey;
import java.util.Date;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String JWT_SECRET = "your-secret-key-change-this-in-production-make-it-at-least-32-characters-long";
    private static final long JWT_EXPIRATION_MS = 86400000; // 24 hours
    private static final SecretKey KEY = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponseDto> register(@Valid @RequestBody RegistrationDto dto)
            throws UsernameExistsException, EmailExistsException {
        User user = userService.registerUser(dto);
        RegistrationResponseDto response = new RegistrationResponseDto(
                user.getExternalId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginDto dto) {
        User user = userService.login(dto);
        String token = generateJwt(user);
        LoginResponseDto response = new LoginResponseDto(
                user.getExternalId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                token);
        return ResponseEntity.ok(response);
    }

    private String generateJwt(User user) {
        return Jwts.builder()
                .setSubject(user.getExternalId().toString())
                .claim("username", user.getUsername())
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION_MS))
                .signWith(KEY, SignatureAlgorithm.HS512)
                .compact();
    }
}
