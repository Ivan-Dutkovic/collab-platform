package com.example.collabplatform.repository;

import com.example.collabplatform.entity.UserProject;
import com.example.collabplatform.entity.UserProjectId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserProjectRepository extends JpaRepository<UserProject, UserProjectId> {

    Optional<UserProject> findAllByProject_IdAndUser_Id(Long projectId, Long userId);

    boolean existsByProject_IdAndUser_Id(Long projectId, Long userId);

    List<UserProject> findAllByProject_Id(Long projectId);

    List<UserProject> findAllByUser_Id(Long userId);


    Optional<UserProject> findByProject_IdAndUser_Id(Long projectId, Long userId);

    void deleteByProject_IdAndUser_Id(Long id, Long userId);
}

