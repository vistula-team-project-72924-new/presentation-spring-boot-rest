package com.example.tasks.controller;

import com.example.tasks.service.CategoryService;

import com.example.tasks.dto.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);
    private final CategoryService service;

    public CategoryController(CategoryService service) { this.service = service; }

    @GetMapping("/{id}")
    CategoryResponse get(@PathVariable Long id) {
        log.info("Controller: GET /api/categories/{}", id);
        return service.get(id);
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    CategoryResponse create(@Valid @RequestBody CategoryRequest body) {
        log.info("Controller: POST /api/categories");
        return service.create(body);
    }
    @PutMapping("/{id}")
    CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest body) {
        log.info("Controller: PUT /api/categories/{}", id);
        return service.update(id, body);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        log.info("Controller: DELETE /api/categories/{}", id);
        service.delete(id);
    }

    @GetMapping
    List<CategoryResponse> list() { return service.list(); }

    @PostMapping("/{id}/merge-into/{targetId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void merge(@PathVariable Long id, @PathVariable Long targetId) { service.merge(id, targetId); }
}
