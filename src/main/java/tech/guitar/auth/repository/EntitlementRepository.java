package tech.guitar.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tech.guitar.auth.entity.EntitlementEntity;

public interface EntitlementRepository extends JpaRepository<EntitlementEntity, Long>{

}
