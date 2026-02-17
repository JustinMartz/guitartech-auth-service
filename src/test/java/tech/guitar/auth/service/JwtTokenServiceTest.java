package tech.guitar.auth.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tech.guitar.auth.AbstractIntegrationTest;
import tech.guitar.auth.domain.User;
import tech.guitar.auth.entity.UserEntity;
import tech.guitar.auth.mapper.UserMapper;
import tech.guitar.auth.testutil.UserEntityBuilder;

@DisplayName("JwtTokenService")
public class JwtTokenServiceTest extends AbstractIntegrationTest {

  @Autowired private JwtTokenService jwtTokenService;

  @Test
  @DisplayName("should generate valid token for user")
  void shouldGenerateValidToken() {
    // Arrange
    UserEntity userEntity = UserEntityBuilder.aUser().build();
    User user = UserMapper.toDomain(userEntity);

    // Act
    String token = jwtTokenService.generateToken(user);

    // Assert
    assertThat(token).isNotNull();
  }
}
