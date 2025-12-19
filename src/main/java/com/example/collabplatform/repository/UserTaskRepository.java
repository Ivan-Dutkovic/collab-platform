package com.example.collabplatform.repository;

import com.example.collabplatform.entity.UserTask;
import com.example.collabplatform.entity.UserTaskId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserTaskRepository extends JpaRepository<UserTask, UserTaskId> {

    List<UserTask> findByTaskId(Long taskId);

    List<UserTask> findByUserId(Long userId);

    Optional<UserTask> findByTaskIdAndUserId(Long taskId, Long userId);

    void deleteByTask_IdAndUser_Id(Long id, Long userId);

    @Modifying
    @Query("""
    DELETE FROM UserTask ut
    WHERE ut.user.id = :userId
      AND ut.task.id IN (
          SELECT t.id FROM Task t WHERE t.project.id = :projectId
      )
""")
    void deleteByUserIdAndProjectId(@Param("userId") Long userId, @Param("projectId") Long projectId);

    List<UserTask> findByUser_Id(Long userId);
}

