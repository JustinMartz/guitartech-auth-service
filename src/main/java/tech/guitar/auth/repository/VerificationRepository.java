package tech.guitar.auth.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tech.guitar.auth.entity.EmailVerificationCodeEntity;

@Repository
public interface VerificationRepository extends JpaRepository<EmailVerificationCodeEntity, String> {
  List<EmailVerificationCodeEntity> findByExpiresAtGreaterThanEqualAndUserEmailEquals(
      Instant nowMinusInterval, String email);

  Optional<EmailVerificationCodeEntity> findByCode(String verificationCode);
}
