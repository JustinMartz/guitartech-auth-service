package tech.guitar.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tech.guitar.auth.entity.PasswordEntity;
import tech.guitar.auth.entity.UserEntity;

@Repository
public interface PasswordRepository extends JpaRepository<PasswordEntity, Long> {
  Optional<PasswordEntity> findByUserExternalId(UUID id);

  void deleteByUser(UserEntity user);
}
