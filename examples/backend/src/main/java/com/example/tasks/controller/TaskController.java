package com.example.tasks.controller;

import com.example.tasks.service.TaskService;

import com.example.tasks.dto.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);
    private final TaskService service;

    public TaskController(TaskService service) { this.service = service; }

    @GetMapping("/{id}")
    TaskResponse get(@PathVariable Long id) {
        log.info("Controller: GET /api/tasks/{}", id);
        return service.get(id);
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    TaskResponse create(@Valid @RequestBody TaskRequest body) {
        log.info("Controller: POST /api/tasks");
        return service.create(body);
    }
    @PutMapping("/{id}")
    TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest body) {
        log.info("Controller: PUT /api/tasks/{}", id);
        return service.update(id, body);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        log.info("Controller: DELETE /api/tasks/{}", id);
        service.delete(id);
    }

    @GetMapping
    List<TaskResponse> search(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean done, @RequestParam(defaultValue = "") String q) {
        log.info("Controller: GET /api/tasks");
        return service.search(categoryId, done, q);
    }
}
