package backend_project.habittracker.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import backend_project.habittracker.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}