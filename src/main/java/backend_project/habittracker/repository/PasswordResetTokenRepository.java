package backend_project.habittracker.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import backend_project.habittracker.domain.PasswordResetToken;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
}