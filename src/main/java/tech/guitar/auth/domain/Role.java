package tech.guitar.auth.domain;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.springframework.hateoas.server.core.Relation;

@Relation(value = "role", collectionRelation = "roles")
public class Role {
  private final Long id;
  private final String name;
  private final String description;
  private final Set<Entitlement> entitlements;

  public Role(Long id, String name, String description, Set<Entitlement> entitlements) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.entitlements = new HashSet<>(entitlements != null ? entitlements : Set.of());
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

  public Set<Entitlement> getEntitlements() {
    return Collections.unmodifiableSet(entitlements);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, description, entitlements);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof Role)) return false;
    Role other = (Role) obj;
    return Objects.equals(id, other.id)
        && Objects.equals(name, other.name)
        && Objects.equals(description, other.description)
        && Objects.equals(entitlements, other.entitlements);
  }
}
