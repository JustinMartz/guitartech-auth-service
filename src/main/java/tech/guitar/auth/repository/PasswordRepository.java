package tech.guitar.auth.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;

public interface PasswordRepository extends JpaRepository<PasswordEntity, Long> {
  Optional<PasswordEntity> findByUserExternalId(UUID id);

  void deleteByUser(UserEntity user);
}
