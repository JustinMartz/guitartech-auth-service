package tech.guitar.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tech.guitar.auth.entity.EmailVerificationEntity;

@Repository
public interface VerificationRepository extends JpaRepository<EmailVerificationEntity, String>{

}
