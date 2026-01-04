package tech.guitar.auth.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.dto.RegistrationResponseDto;
import tech.guitar.auth.dto.UpdateUserDto;
import tech.guitar.auth.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PutMapping("/{id}")
    public ResponseEntity<RegistrationResponseDto> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserDto dto) {
        User user = userService.updateUser(id, dto);
        RegistrationResponseDto response = new RegistrationResponseDto(
            user.getExternalId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole()
        );
        return ResponseEntity.ok(response);
    }
}
