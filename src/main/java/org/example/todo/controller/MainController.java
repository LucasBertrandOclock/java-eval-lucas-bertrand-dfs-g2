package org.example.todo.controller;

import jakarta.servlet.http.HttpSession;
import org.example.todo.model.User;
import org.example.todo.service.TaskService;
import org.example.todo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MainController {

    private final UserService userService;
    private final TaskService taskService;

    public MainController(UserService userService, TaskService taskService) {
        this.userService = userService;
        this.taskService = taskService;

        initDefaultUser();
    }

    public void initDefaultUser() {
        userService.createUser("Default", "User", "default@example.com", "azerty");
        System.out.println("Utilisateur 'default' créé (ou déjà existant).");
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String email,
                              @RequestParam String password,
                              HttpSession session) {
        return userService.login(email, password).map(user -> {
            session.setAttribute("user", user);
            return "redirect:/tasks";
        }).orElse("login");
    }

    @GetMapping("/signup")
    public String signupForm() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signupSubmit(@RequestParam String firstName,
                               @RequestParam String lastName,
                               @RequestParam String email,
                               @RequestParam String password) {
        userService.createUser(firstName, lastName, email, password);
        return "redirect:/login";
    }

    @GetMapping("/tasks")
    public String tasks(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("tasks", taskService.getTasks(user));
        return "tasks";
    }

    @PostMapping("/tasks")
    public String addTask(@RequestParam String description, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            taskService.addTask(user, description);
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/toggle")
    public String toggleTask(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            taskService.toggleTask(id);
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            taskService.deleteTask(id);
        }
        return "redirect:/tasks";
    }
}
