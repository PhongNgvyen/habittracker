package backend_project.habittracker.web;

import java.util.List;
import java.util.Optional;

import backend_project.habittracker.domain.Habit;
import backend_project.habittracker.domain.HabitEntry;
import backend_project.habittracker.repository.HabitEntryRepository;
import backend_project.habittracker.repository.HabitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/entries")
public class HabitEntryController {

    @Autowired
    private HabitEntryRepository habitEntryRepository;

    @Autowired
    private HabitRepository habitRepository;

    @GetMapping
    public List<HabitEntry> getAllEntries() {
        return habitEntryRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HabitEntry> getEntryById(@PathVariable Long id) {
        Optional<HabitEntry> entry = habitEntryRepository.findById(id);
        return entry.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/habit/{habitId}")
    public List<HabitEntry> getEntriesByHabitId(@PathVariable Long habitId) {
        return habitEntryRepository.findByHabitIdOrderByEntryDateAsc(habitId);
    }

    @PostMapping
    public ResponseEntity<?> createEntry(@RequestBody HabitEntry entry) {
        if (entry.getHabit() == null || entry.getHabit().getId() == null) {
            return ResponseEntity.badRequest().body("Habit id is required");
        }

        if (entry.getEntryDate() == null) {
            return ResponseEntity.badRequest().body("Entry date is required");
        }

        Optional<Habit> habitOptional = habitRepository.findById(entry.getHabit().getId());
        if (habitOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Habit not found");
        }

        if (habitEntryRepository.existsByHabitIdAndEntryDate(entry.getHabit().getId(), entry.getEntryDate())) {
            return ResponseEntity.badRequest().body("Entry for this date already exists");
        }

        entry.setHabit(habitOptional.get());

        HabitEntry savedEntry = habitEntryRepository.save(entry);
        return ResponseEntity.ok(savedEntry);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEntry(@PathVariable Long id, @RequestBody HabitEntry updatedEntry) {
        Optional<HabitEntry> existingEntryOptional = habitEntryRepository.findById(id);

        if (existingEntryOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        HabitEntry existingEntry = existingEntryOptional.get();

        if (updatedEntry.getEntryDate() == null) {
            return ResponseEntity.badRequest().body("Entry date is required");
        }

        if (!existingEntry.getEntryDate().equals(updatedEntry.getEntryDate())) {
            boolean duplicateExists = habitEntryRepository.existsByHabitIdAndEntryDate(
                    existingEntry.getHabit().getId(),
                    updatedEntry.getEntryDate()
            );

            if (duplicateExists) {
                return ResponseEntity.badRequest().body("Entry for this date already exists");
            }
        }

        existingEntry.setEntryDate(updatedEntry.getEntryDate());
        existingEntry.setCompleted(updatedEntry.isCompleted());
        existingEntry.setNotes(updatedEntry.getNotes());

        HabitEntry savedEntry = habitEntryRepository.save(existingEntry);
        return ResponseEntity.ok(savedEntry);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEntry(@PathVariable Long id) {
        if (!habitEntryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        habitEntryRepository.deleteById(id);
        return ResponseEntity.ok("Entry deleted successfully");
    }
}