package tech.guitar.auth.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tech.guitar.auth.entity.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
  boolean existsByUsername(String username);

  boolean existsByEmail(String email);

  Optional<UserEntity> findByEmail(String email);

  Optional<UserEntity> findByExternalId(UUID externalId);

  @EntityGraph(attributePaths = {"roles", "roles.entitlements"})
  Optional<UserEntity> findByUsername(String username);
}
