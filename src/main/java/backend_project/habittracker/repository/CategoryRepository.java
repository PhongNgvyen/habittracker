package backend_project.habittracker.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import backend_project.habittracker.domain.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);
}