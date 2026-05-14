package tech.guitar.auth.domain;

import java.time.Instant;

public class Password {
  private Long id;
  private User user;
  private String password;
  private Instant updatedAt;

  public Password() {}

  public Long getId() {
    return id;
  }

  public Password setId(Long id) {
    this.id = id;
    return this;
  }

  public User getUser() {
    return user;
  }

  public Password setUser(User user) {
    this.user = user;
    return this;
  }

  public String getPassword() {
    return password;
  }

  public Password setPassword(String password) {
    this.password = password;
    return this;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public Password setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
    return this;
  }
}
