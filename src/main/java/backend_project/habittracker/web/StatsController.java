package backend_project.habittracker.web;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import backend_project.habittracker.domain.Habit;
import backend_project.habittracker.domain.HabitEntry;
import backend_project.habittracker.domain.User;
import backend_project.habittracker.repository.HabitEntryRepository;
import backend_project.habittracker.repository.HabitRepository;
import backend_project.habittracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private HabitEntryRepository habitEntryRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{habitId}")
    public ResponseEntity<?> getHabitStats(@PathVariable Long habitId, Authentication authentication) {
        User currentUser = userRepository.findByUsername(authentication.getName()).orElse(null);

        if (currentUser == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        Optional<Habit> habitOptional = habitRepository.findById(habitId);

        if (habitOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Habit habit = habitOptional.get();

        if (!"ADMIN".equals(currentUser.getRole()) && !habit.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).body("Access denied");
        }

        List<HabitEntry> entries = habitEntryRepository.findByHabitIdOrderByEntryDateAsc(habitId);

        long completedCount = entries.stream()
                .filter(HabitEntry::isCompleted)
                .count();

        double successRate = entries.isEmpty()
                ? 0.0
                : (completedCount * 100.0) / entries.size();

        int streak = calculateCurrentStreak(entries, habit.getFrequency());

        return ResponseEntity.ok(new HabitStatsResponse(
                habit.getId(),
                habit.getName(),
                entries.size(),
                completedCount,
                successRate,
                streak
        ));
    }

    private int calculateCurrentStreak(List<HabitEntry> entries, String frequency) {
        if (entries.isEmpty()) {
            return 0;
        }

        List<HabitEntry> completedEntries = entries.stream()
                .filter(HabitEntry::isCompleted)
                .toList();

        if (completedEntries.isEmpty()) {
            return 0;
        }

        int streak = 0;
        LocalDate expectedDate = completedEntries.get(completedEntries.size() - 1).getEntryDate();

        for (int i = completedEntries.size() - 1; i >= 0; i--) {
            LocalDate currentDate = completedEntries.get(i).getEntryDate();

            if (currentDate.equals(expectedDate)) {
                streak++;

                if ("WEEKLY".equalsIgnoreCase(frequency)) {
                    expectedDate = expectedDate.minusWeeks(1);
                } else {
                    expectedDate = expectedDate.minusDays(1);
                }
            } else {
                break;
            }
        }

        return streak;
    }

    public static class HabitStatsResponse {
        private Long habitId;
        private String habitName;
        private int totalEntries;
        private long completedEntries;
        private double successRate;
        private int currentStreak;

        public HabitStatsResponse(Long habitId, String habitName, int totalEntries, long completedEntries, double successRate, int currentStreak) {
            this.habitId = habitId;
            this.habitName = habitName;
            this.totalEntries = totalEntries;
            this.completedEntries = completedEntries;
            this.successRate = successRate;
            this.currentStreak = currentStreak;
        }

        public Long getHabitId() {
            return habitId;
        }

        public String getHabitName() {
            return habitName;
        }

        public int getTotalEntries() {
            return totalEntries;
        }

        public long getCompletedEntries() {
            return completedEntries;
        }

        public double getSuccessRate() {
            return successRate;
        }

        public int getCurrentStreak() {
            return currentStreak;
        }
    }
}
