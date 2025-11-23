package swadharmasetu.sanathana.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import swadharmasetu.sanathana.entity.PasswordResetOtp;

import java.util.Optional;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {
    Optional<PasswordResetOtp> findByEmail(String email);
    void deleteByEmail(String email);
}
