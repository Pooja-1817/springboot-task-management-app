package com.app.demo.services;

import com.app.demo.exception.TaskNotFoundException;
import com.app.demo.model.Task;
import com.app.demo.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void getAllTasksReturnsRepositoryResults() {
        List<Task> expectedTasks = List.of(new Task(), new Task());
        when(taskRepository.findAll()).thenReturn(expectedTasks);

        List<Task> actualTasks = taskService.getAllTasks();

        assertSame(expectedTasks, actualTasks);
        verify(taskRepository).findAll();
    }

    @Test
    void createTaskBuildsTaskAndSavesIt() {
        taskService.createTask("Buy milk", "MORNING");

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(taskCaptor.capture());

        Task savedTask = taskCaptor.getValue();
        assertEquals("Buy milk", savedTask.getTitle());
        assertEquals("MORNING", savedTask.getCategory());
        assertFalse(savedTask.isCompleted());
    }

    @Test
    void deleteTaskDelegatesToRepository() {
        taskService.deleteTask(5L);

        verify(taskRepository).deleteById(5L);
    }

    @Test
    void toggleTaskFlipsCompletedFlagAndSavesTask() {
        Task task = new Task();
        task.setId(1L);
        task.setCompleted(false);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.toggleTask(1L);

        assertTrue(task.isCompleted());
        verify(taskRepository).findById(1L);
        verify(taskRepository).save(task);
    }

    @Test
    void toggleTaskThrowsWhenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.toggleTask(99L)
        );

        assertEquals("Task not found", exception.getMessage());
        verify(taskRepository).findById(99L);
    }

    @Test
    void getTaskByIdReturnsTaskWhenFound() {
        Task task = new Task();
        task.setId(2L);
        when(taskRepository.findById(2L)).thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(2L);

        assertSame(task, result);
        verify(taskRepository).findById(2L);
    }

    @Test
    void getTaskByIdThrowsWhenTaskDoesNotExist() {
        when(taskRepository.findById(42L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(42L)
        );

        assertEquals("Task not found", exception.getMessage());
        verify(taskRepository).findById(42L);
    }

    @Test
    void editTaskUpdatesTitleAndSavesTask() {
        Task task = new Task();
        task.setId(3L);
        task.setTitle("Old title");
        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));

        taskService.editTask(3L, "New title");

        assertEquals("New title", task.getTitle());
        verify(taskRepository).findById(3L);
        verify(taskRepository).save(task);
    }

    @Test
    void editTaskThrowsWhenTaskDoesNotExist() {
        when(taskRepository.findById(7L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.editTask(7L, "Updated")
        );

        assertEquals("Task not found", exception.getMessage());
        verify(taskRepository).findById(7L);
    }

    @Test
    void getFilteredTasksDelegatesToCustomRepositoryMethod() {
        List<Task> filteredTasks = List.of(new Task());
        when(taskRepository.searchTasks("book", "EVENING")).thenReturn(filteredTasks);

        List<Task> result = taskService.getFilteredTasks("book", "EVENING");

        assertSame(filteredTasks, result);
        verify(taskRepository, times(1)).searchTasks("book", "EVENING");
    }
}
