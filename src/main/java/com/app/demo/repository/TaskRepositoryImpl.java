package com.app.demo.repository;

import com.app.demo.model.Task;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TaskRepositoryImpl implements TaskRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Task> searchTasks(String search, String category) {
        StringBuilder sql = new StringBuilder("SELECT * FROM task WHERE 1 = 1");

        boolean hasSearch = search != null && !search.isBlank();
        boolean hasCategory = category != null && !category.isBlank();

        if (hasSearch) {
            sql.append(" AND LOWER(title) LIKE LOWER(:search)");
        }

        if (hasCategory) {
            sql.append(" AND category = :category");
        }

        sql.append(" ORDER BY id DESC");

        Query query = entityManager.createNativeQuery(sql.toString(), Task.class);

        if (hasSearch) {
            query.setParameter("search", "%" + search.trim() + "%");
        }

        if (hasCategory) {
            query.setParameter("category", category.trim());
        }

        @SuppressWarnings("unchecked")
        List<Task> tasks = query.getResultList();
        return tasks;
    }
}
