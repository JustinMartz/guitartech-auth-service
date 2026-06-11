package tech.guitar.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.hibernate.annotations.CreationTimestamp;

@Entity(name = "Role")
@Table(name = "role")
public class RoleEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 50)
  private String name;

  @Column(length = 255)
  private String description;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "role_entitlement",
      joinColumns = @JoinColumn(name = "role_id"),
      inverseJoinColumns = @JoinColumn(name = "entitlement_id"))
  private Set<EntitlementEntity> entitlements = new HashSet<>();

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  public RoleEntity() {}

  public RoleEntity(Long id, String name, String description, Set<EntitlementEntity> entitlements) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.entitlements = entitlements;
  }

  public void addEntitlement(EntitlementEntity entitlement) {
    this.entitlements.add(entitlement);
  }

  public void removeEntitlement(EntitlementEntity entitlement) {
    this.entitlements.remove(entitlement);
  }

  public Long getId() {
    return id;
  }

  public RoleEntity setId(Long id) {
    this.id = id;
    return this;
  }

  public String getName() {
    return name;
  }

  public RoleEntity setName(String name) {
    this.name = name;
    return this;
  }

  public String getDescription() {
    return description;
  }

  public RoleEntity setDescription(String description) {
    this.description = description;
    return this;
  }

  public Set<EntitlementEntity> getEntitlements() {
    return entitlements;
  }

  public RoleEntity setEntitlements(Set<EntitlementEntity> entitlements) {
    this.entitlements = entitlements;
    return this;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public RoleEntity setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
    return this;
  }

  @Override
  public int hashCode() {
    return Objects.hash(name);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof RoleEntity)) return false;
    RoleEntity other = (RoleEntity) obj;
    return Objects.equals(name, other.name);
  }
}
