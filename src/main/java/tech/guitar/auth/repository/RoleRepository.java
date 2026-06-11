package tech.guitar.auth.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import tech.guitar.auth.entity.RoleEntity;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
  Optional<RoleEntity> findByName(String name);
}
