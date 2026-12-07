package com.example.tasks.model;


import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String title;
    private boolean done;
    private LocalDate dueDate;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private Category category;

    public void update(String title, boolean done, LocalDate dueDate, Category category) {
        this.title = title; this.done = done; this.dueDate = dueDate; this.category = category;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public boolean isDone() { return done; }
    public LocalDate getDueDate() { return dueDate; }
    public Category getCategory() { return category; }
}
