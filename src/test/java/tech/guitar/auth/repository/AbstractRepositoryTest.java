package tech.guitar.auth.repository;

import jakarta.persistence.EntityManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;

import tech.guitar.auth.AbstractIntegrationTest;

public abstract class AbstractRepositoryTest extends AbstractIntegrationTest {

  @Autowired protected EntityManager entityManager;
  @Autowired private DataSource dataSource;

  @Override
  @AfterEach
  protected void cleanupDatabase() {
    entityManager.clear();
    try (Connection conn = dataSource.getConnection();
        Statement stmt = conn.createStatement()) {
      stmt.execute("DELETE FROM auth_user");
    } catch (SQLException e) {
      throw new RuntimeException("Failed to clean up database", e);
    }
  }
}
