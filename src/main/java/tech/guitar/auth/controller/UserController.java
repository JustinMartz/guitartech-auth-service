package tech.guitar.auth.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationResponseDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.service.UserService;

import javax.crypto.SecretKey;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final String JWT_SECRET = "your-secret-key-change-this-in-production-make-it-at-least-32-characters-long";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());

    @Autowired
    private UserService userService;

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserDto dto,
            HttpServletRequest request,
            Authentication authentication) {

        UUID authenticatedUserId = extractUserIdFromToken(request);

        if (!id.equals(authenticatedUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("You can only update your own user record.");
        }

        User user = userService.updateUser(id, dto);
        RegistrationResponseDto response = new RegistrationResponseDto(
            user.getExternalId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole()
        );
        return ResponseEntity.ok(response);
    }

    private UUID extractUserIdFromToken(HttpServletRequest request) {
        String token = getJwtFromRequest(request);
        if (token == null) {
            return null;
        }

        Claims claims = Jwts.parserBuilder()
            .setSigningKey(KEY)
            .build()
            .parseClaimsJws(token)
            .getBody();

        return UUID.fromString(claims.getSubject());
    }

    private String extractRoleFromToken(HttpServletRequest request) {
        String token = getJwtFromRequest(request);
        if (token == null) {
            return null;
        }

        Claims claims = Jwts.parserBuilder()
            .setSigningKey(KEY)
            .build()
            .parseClaimsJws(token)
            .getBody();

        return (String) claims.get("role");
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
