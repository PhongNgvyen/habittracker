package backend_project.habittracker.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import backend_project.habittracker.domain.HabitEntry;

public interface HabitEntryRepository extends JpaRepository<HabitEntry, Long> {
    List<HabitEntry> findByHabitId(Long habitId);
    List<HabitEntry> findByHabitIdOrderByEntryDateAsc(Long habitId);
    List<HabitEntry> findByHabitIdAndCompletedTrue(Long habitId);
    boolean existsByHabitIdAndEntryDate(Long habitId, LocalDate entryDate);
}