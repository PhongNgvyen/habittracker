package backend_project.habittracker.web;

import backend_project.habittracker.domain.User;
import backend_project.habittracker.repository.CategoryRepository;
import backend_project.habittracker.repository.HabitRepository;
import backend_project.habittracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HabitPageController {

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/habits-page")
    public String habitsPage(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("habits", habitRepository.findByUser(user));
        model.addAttribute("categories", categoryRepository.findAll());

        return "habits";
    }
}