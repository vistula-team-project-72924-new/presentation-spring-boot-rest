package com.example.tasks.dto;

import com.example.tasks.model.Category;
import com.example.tasks.model.Task;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class Dtos {
    public record CategoryRequest(@NotBlank @Size(max = 50) String name) {}
    public record CategoryResponse(Long id, String name) {
        public static CategoryResponse of(Category c) { return new CategoryResponse(c.getId(), c.getName()); }
    }
    public record TaskRequest(@NotBlank @Size(max = 120) String title, Boolean done,
                              LocalDate dueDate, @NotNull Long categoryId) {
        public TaskRequest { done = done != null && done; }
    }
    public record TaskResponse(Long id, String title, boolean done, LocalDate dueDate,
                               Long categoryId, String categoryName) {
        public static TaskResponse of(Task t) {
            return new TaskResponse(t.getId(), t.getTitle(), t.isDone(), t.getDueDate(),
                    t.getCategory().getId(), t.getCategory().getName());
        }
    }
}
