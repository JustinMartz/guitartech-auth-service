package tech.guitar.auth.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tech.guitar.auth.entity.UserEntity;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
  boolean existsByUsername(String username);

  boolean existsByEmail(String email);

  Optional<UserEntity> findByUsername(String username);

  Optional<UserEntity> findByEmail(String email);

  Optional<UserEntity> findByExternalId(UUID externalId);

  @Query(
      "SELECT u FROM UserEntity u "
          + "LEFT JOIN FETCH u.roles r "
          + "LEFT JOIN FETCH r.entitlements "
          + "WHERE u.username = :username")
  Optional<UserEntity> findByUsernameWithSecurityGraph(String username);
}
