package com.example.collabplatform.repository;

import com.example.collabplatform.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    void deleteByCategory_Id(Long categoryId);

    List<Task> findAllByProject_IdOrderByCategory_PositionAscPositionAsc(Long projectId);

    List<Task> findAllByCategory_IdOrderByPositionAsc(Long categoryId);

    @Query("SELECT MAX(t.position) FROM Task t WHERE t.category.id = :categoryId")
    Integer findMaxPositionByCategoryId(Long categoryId);

    @Modifying
    @Query("UPDATE Task t SET t.position = t.position - 1 WHERE t.category.id = :categoryId AND t.position > :pos")
    void shiftPositionsDown(Long categoryId, Integer pos);

    @Modifying
    @Query("UPDATE Task t SET t.position = t.position + 1 WHERE t.category.id = :categoryId AND t.position >= :startPos")
    void shiftPositionsUp(Long categoryId, Integer startPos);

    @Modifying
    @Query("UPDATE Task t SET t.position = t.position + 1 "
            + "WHERE t.category.id = :categoryId AND t.position BETWEEN :from AND :to")
    void shiftRangeUp(Long categoryId, Integer from, Integer to);

    @Modifying
    @Query("UPDATE Task t SET t.position = t.position - 1 "
            + "WHERE t.category.id = :categoryId AND t.position BETWEEN :from AND :to")
    void shiftRangeDown(Long categoryId, Integer from, Integer to);

}

