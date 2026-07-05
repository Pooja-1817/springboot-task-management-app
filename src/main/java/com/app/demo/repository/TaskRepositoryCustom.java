package com.app.demo.repository;

import com.app.demo.model.Task;

import java.util.List;

public interface TaskRepositoryCustom {
    List<Task> searchTasks(String search, String category);
}
