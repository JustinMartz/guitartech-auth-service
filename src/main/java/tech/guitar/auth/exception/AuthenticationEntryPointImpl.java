package tech.guitar.auth.exception;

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
  private static final String JAKARTA_ERROR_ATTRIBUTE = "jakarta.servlet.error.status_code";
  private static final String NOT_FOUND_MESSAGE = "That resource does not exist.";

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException, ServletException {
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

    if (request.getAttribute(JAKARTA_ERROR_ATTRIBUTE) != null) {
      int originalStatus = (int) request.getAttribute(JAKARTA_ERROR_ATTRIBUTE);
      if (originalStatus == HttpStatus.NOT_FOUND.value()) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        String errorJson =
            new GuitarTechApiMessage(NOT_FOUND_MESSAGE, HttpStatus.NOT_FOUND).toString();
        response.getWriter().write(errorJson);
        return;
      }
    }

    response.setStatus(HttpStatus.UNAUTHORIZED.value());

    String errorJson =
        new GuitarTechApiMessage(UNAUTHORIZED_MESSAGE, HttpStatus.UNAUTHORIZED).toString();

    response.getWriter().write(errorJson);
  }
}
