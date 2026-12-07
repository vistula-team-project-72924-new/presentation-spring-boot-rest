package com.example.tasks.service;

import com.example.tasks.model.Category;
import com.example.tasks.repository.CategoryRepository;
import com.example.tasks.repository.TaskRepository;
import com.example.tasks.error.Errors;

import com.example.tasks.dto.Dtos.*;
import java.util.List;
import org.slf4j.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoryService {
    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);
    private final CategoryRepository categories;
    private final TaskRepository tasks;

    public CategoryService(CategoryRepository categories, TaskRepository tasks) {
        this.categories = categories; this.tasks = tasks;
    }
    Category require(Long id) {
        return categories.findById(id).orElseThrow(() -> Errors.of(HttpStatus.NOT_FOUND, "Category " + id + " not found"));
    }
    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categories.findAll(Sort.by("name")).stream().map(CategoryResponse::of).toList();
    }
    @Transactional(readOnly = true)
    public CategoryResponse get(Long id) { return CategoryResponse.of(require(id)); }

    public CategoryResponse create(CategoryRequest r) {
        log.info("Service: create category");
        return CategoryResponse.of(categories.save(new Category(r.name().trim())));
    }
    public CategoryResponse update(Long id, CategoryRequest r) {
        log.info("Service: rename category {}", id);
        Category c = require(id);
        c.rename(r.name().trim());
        return CategoryResponse.of(c);
    }
    public void delete(Long id) {
        log.info("Service: delete category {}", id);
        Category c = require(id);
        if (tasks.existsByCategoryId(id)) throw Errors.of(HttpStatus.CONFLICT, "Category still has tasks");
        categories.delete(c);
    }
    /** One transaction: if the delete fails, the task move is rolled back. */
    public void merge(Long sourceId, Long targetId) {
        if (sourceId.equals(targetId)) throw Errors.of(HttpStatus.BAD_REQUEST, "Choose two different categories");
        require(sourceId);
        int moved = tasks.moveAll(sourceId, require(targetId));
        categories.deleteById(sourceId);
        log.info("Service: merged {} into {}, moved {} tasks", sourceId, targetId, moved);
    }
}
