package backend_project.habittracker;

import backend_project.habittracker.domain.Category;
import backend_project.habittracker.domain.User;
import backend_project.habittracker.repository.CategoryRepository;
import backend_project.habittracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@habittracker.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }

        if (userRepository.findByUsername("user").isEmpty()) {
            User user = new User();
            user.setUsername("user");
            user.setEmail("user@habittracker.com");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setRole("USER");
            userRepository.save(user);
        }

        if (categoryRepository.findByName("Health").isEmpty()) {
            categoryRepository.save(new Category("Health"));
        }

        if (categoryRepository.findByName("Study").isEmpty()) {
            categoryRepository.save(new Category("Study"));
        }

        if (categoryRepository.findByName("Exercise").isEmpty()) {
            categoryRepository.save(new Category("Exercise"));
        }
    }
}