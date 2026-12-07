package com.example.tasks.service;

import com.example.tasks.model.Task;
import com.example.tasks.repository.TaskRepository;
import com.example.tasks.error.Errors;

import com.example.tasks.dto.Dtos.*;
import java.util.List;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    private final TaskRepository tasks;
    private final CategoryService categories;

    public TaskService(TaskRepository tasks, CategoryService categories) {
        this.tasks = tasks; this.categories = categories;
    }
    private Task require(Long id) {
        return tasks.findById(id).orElseThrow(() -> Errors.of(HttpStatus.NOT_FOUND, "Task " + id + " not found"));
    }
    @Transactional(readOnly = true)
    public List<TaskResponse> search(Long categoryId, Boolean done, String q) {
        log.info("Service: search categoryId={} done={} q={}", categoryId, done, q);
        return tasks.search(categoryId, done, q).stream().map(TaskResponse::of).toList();
    }
    @Transactional(readOnly = true)
    public TaskResponse get(Long id) { return TaskResponse.of(require(id)); }

    public TaskResponse create(TaskRequest r) { return save(new Task(), r); }
    public TaskResponse update(Long id, TaskRequest r) { return save(require(id), r); }
    public void delete(Long id) {
        log.info("Service: delete task {}", id);
        tasks.delete(require(id));
    }

    private TaskResponse save(Task t, TaskRequest r) {
        log.info("Service: save task");
        t.update(r.title().trim(), r.done(), r.dueDate(), categories.require(r.categoryId()));
        return TaskResponse.of(tasks.save(t));
    }
}
