package com.example.collabplatform.repository;

import com.example.collabplatform.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByProject_IdOrderByPosition(Long projectId);

    Category findFirstByProject_IdOrderByPosition(Long id);

    Category findByProject_IdAndId(Long projectId, Long id);

    @Query("select max(c.position) from Category c where c.project.id = :projectId")
    Integer findMaxPositionByProjectId(Long projectId);

    List<Category> findByProjectIdOrderByPositionAsc(Long projectId);
}

