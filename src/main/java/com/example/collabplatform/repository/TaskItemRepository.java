package com.example.collabplatform.repository;

import com.example.collabplatform.entity.TaskItem;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskItemRepository extends JpaRepository<TaskItem, Long> {

    @Query("SELECT COALESCE(MAX(t.position), 0) FROM TaskItem t WHERE t.task.id = :taskId")
    int findMaxPositionByTaskId(@Param("taskId") Long taskId);

    List<TaskItem> findByTaskId(Long taskId);

    @Modifying
    @Transactional
    @Query("UPDATE TaskItem t " +
            "SET t.position = t.position - 1 " +
            "WHERE t.task.id = :taskId AND t.position > :fromPosition")
    void shiftPositionsDownAfterDeletion(@Param("taskId") Long taskId,
                                         @Param("fromPosition") int fromPosition);

    @Modifying
    @Query("UPDATE TaskItem t SET t.position = t.position + 1 " +
            "WHERE t.task.id = :taskId AND t.position BETWEEN :start AND :end")
    void shiftRangeUp(@Param("taskId") Long taskId, @Param("start") Integer start, @Param("end") Integer end);

    @Modifying
    @Query("UPDATE TaskItem t SET t.position = t.position - 1 " +
            "WHERE t.task.id = :taskId AND t.position BETWEEN :start AND :end")
    void shiftRangeDown(@Param("taskId") Long taskId, @Param("start") Integer start, @Param("end") Integer end);

    List<TaskItem> findAllByTaskIdOrderByPositionAsc(Long taskId);
}

