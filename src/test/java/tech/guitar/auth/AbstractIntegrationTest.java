package tech.guitar.auth;

import java.util.TimeZone;
import org.junit.jupiter.api.AfterEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

  static {
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
  }

  @Container
  @ServiceConnection
  @SuppressWarnings("resource")
  static PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("guitartech_auth_service_test")
          .withUsername("test")
          .withPassword("test")
          .withReuse(false)
          .withCommand("-c", "timezone=UTC");

  @AfterEach
  protected void cleanupDatabase() {
    // Subclasses can override to clean specific tables
  }
}
