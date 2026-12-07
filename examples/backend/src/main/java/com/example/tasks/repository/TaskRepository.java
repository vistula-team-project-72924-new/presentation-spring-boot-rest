package com.example.tasks.repository;

import com.example.tasks.model.Category;
import com.example.tasks.model.Task;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {
    @EntityGraph(attributePaths = "category")
    @Query("""
        select t from Task t
        where (cast(:categoryId as Long) is null or t.category.id = :categoryId)
          and (cast(:done as Boolean) is null or t.done = :done)
          and lower(t.title) like lower(concat('%', :q, '%'))
        order by t.id""")
    List<Task> search(@Param("categoryId") Long categoryId, @Param("done") Boolean done, @Param("q") String q);

    boolean existsByCategoryId(Long categoryId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Task t set t.category = :target where t.category.id = :sourceId")
    int moveAll(@Param("sourceId") Long sourceId, @Param("target") Category target);
}
