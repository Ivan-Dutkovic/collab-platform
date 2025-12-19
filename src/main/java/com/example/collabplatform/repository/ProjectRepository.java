package com.example.collabplatform.repository;

import com.example.collabplatform.entity.Project;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findAllByTenant_Id(Long tenantId);


    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN UserProject pu ON pu.project = p " +
            "WHERE p.createdBy.id = :userId OR pu.user.id = :userId")
    List<Project> findAllAccessibleByUserId(@Param("userId") Long userId);


    boolean existsByTenantIdAndName(Long tenantId, String name);

    List<Project> findAllByCreatedBy_Id(Long createdById);
}

