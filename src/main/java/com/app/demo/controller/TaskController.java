package com.app.demo.controller;

import com.app.demo.model.Task;
import com.app.demo.services.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
//@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public String getTasks(@RequestParam(required = false) String search,
                           @RequestParam(required = false) String category,
                           Model model){

        List<Task> tasks = taskService.getFilteredTasks(search, category);

        model.addAttribute("tasks", tasks);
        model.addAttribute("selectedCategory", category);
        return "tasks";
    }

    @PostMapping
    public String createTask(@RequestParam String title,@RequestParam String category){
        taskService.createTask(title,category);
        return "redirect:/";
    }

    @GetMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id){
        taskService.deleteTask(id);
        return "redirect:/";
    }

    @GetMapping("/{id}/toggle")
    public String toggleTask(@PathVariable Long id){
        taskService.toggleTask(id);
        return "redirect:/";
    }


    @GetMapping("/{id}/edit")
    public String getTaskById(@PathVariable Long id, Model model){
        Task task = taskService.getTaskById(id);
        model.addAttribute("task",task);
        return "edit-task";
    }

    @PostMapping("/{id}/edit")
    public String editTask(@PathVariable Long id, @RequestParam String title){
        taskService.editTask(id, title);
        return "redirect:/";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
