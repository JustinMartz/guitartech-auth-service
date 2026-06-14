package tech.guitar.auth.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint {

  private static final String UNAUTHORIZED_MESSAGE =
      "Authentication required. Requests need a valid Authentication Bearer token.";

  public AuthenticationEntryPointImpl() {}

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException, ServletException {

    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setStatus(HttpStatus.UNAUTHORIZED.value());

    String jsonResponse =
        String.format(
            "{\"message\":\"%s\",\"httpStatus\":\"%s\"}",
            UNAUTHORIZED_MESSAGE, HttpStatus.UNAUTHORIZED.name());
    response.getWriter().write(jsonResponse);
  }
}
