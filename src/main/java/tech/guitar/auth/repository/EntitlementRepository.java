package tech.guitar.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.guitar.auth.entity.EntitlementEntity;

public interface EntitlementRepository extends JpaRepository<EntitlementEntity, Long> {
    Optional<EntitlementEntity> findByName(String name);
}
