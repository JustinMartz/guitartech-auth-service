package tech.guitar.auth.domain;

import java.util.Objects;

public class Entitlement {
  private final Long id;
  private final String name;
  private final String description;

  public Entitlement(Long id, String name, String description) {
    this.id = id;
    this.name = name;
    this.description = description;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, description);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof Entitlement)) return false;
    Entitlement other = (Entitlement) obj;
    return Objects.equals(id, other.id)
        && Objects.equals(name, other.name)
        && Objects.equals(description, other.description);
  }
}
