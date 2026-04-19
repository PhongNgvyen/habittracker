package backend_project.habittracker.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import backend_project.habittracker.domain.Habit;
import backend_project.habittracker.domain.User;

public interface HabitRepository extends JpaRepository<Habit, Long> {
    List<Habit> findByUser(User user);
    List<Habit> findByUserId(Long userId);
    List<Habit> findByCategoryId(Long categoryId);
}