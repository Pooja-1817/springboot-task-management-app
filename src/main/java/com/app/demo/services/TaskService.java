package com.app.demo.services;

import com.app.demo.model.Task;
import com.app.demo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import com.app.demo.exception.TaskNotFoundException;

import java.util.List;

@Service

public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {

        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {

        return taskRepository.findAll();
    }

    public void createTask(String title, String category) {
        Task task = new Task();
        task.setTitle(title);
        task.setCompleted(false);
        task.setCategory(category);
        taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    public void toggleTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));
        task.setCompleted(!task.isCompleted());
        taskRepository.save(task);
    }


    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));
    }

    public void editTask(Long id, String title) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        task.setTitle(title);

        taskRepository.save(task);
    }

    public List<Task> getFilteredTasks(String search, String category) {
        return taskRepository.searchTasks(search, category);
    }
}
