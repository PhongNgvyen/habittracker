package backend_project.habittracker.web;

import java.util.List;
import java.util.Optional;

import backend_project.habittracker.domain.Category;
import backend_project.habittracker.domain.Habit;
import backend_project.habittracker.domain.User;
import backend_project.habittracker.repository.CategoryRepository;
import backend_project.habittracker.repository.HabitRepository;
import backend_project.habittracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/habits")
public class HabitController {

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping
    public List<Habit> getAllHabits() {
        return habitRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Habit> getHabitById(@PathVariable Long id) {
        Optional<Habit> habit = habitRepository.findById(id);
        return habit.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createHabit(@RequestBody Habit habit) {
        if (habit.getUser() == null || habit.getUser().getId() == null) {
            return ResponseEntity.badRequest().body("User id is required");
        }

        Optional<User> userOptional = userRepository.findById(habit.getUser().getId());
        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }

        habit.setUser(userOptional.get());

        if (habit.getCategory() != null && habit.getCategory().getId() != null) {
            Optional<Category> categoryOptional = categoryRepository.findById(habit.getCategory().getId());
            if (categoryOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Category not found");
            }
            habit.setCategory(categoryOptional.get());
        }

        Habit savedHabit = habitRepository.save(habit);
        return ResponseEntity.ok(savedHabit);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateHabit(@PathVariable Long id, @RequestBody Habit updatedHabit) {
        Optional<Habit> existingHabitOptional = habitRepository.findById(id);

        if (existingHabitOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Habit existingHabit = existingHabitOptional.get();
        existingHabit.setName(updatedHabit.getName());
        existingHabit.setDescription(updatedHabit.getDescription());
        existingHabit.setFrequency(updatedHabit.getFrequency());
        existingHabit.setStartDate(updatedHabit.getStartDate());
        existingHabit.setActive(updatedHabit.isActive());

        if (updatedHabit.getCategory() != null && updatedHabit.getCategory().getId() != null) {
            Optional<Category> categoryOptional = categoryRepository.findById(updatedHabit.getCategory().getId());
            if (categoryOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Category not found");
            }
            existingHabit.setCategory(categoryOptional.get());
        } else {
            existingHabit.setCategory(null);
        }

        Habit savedHabit = habitRepository.save(existingHabit);
        return ResponseEntity.ok(savedHabit);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteHabit(@PathVariable Long id) {
        if (!habitRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        habitRepository.deleteById(id);
        return ResponseEntity.ok("Habit deleted successfully");
    }
}