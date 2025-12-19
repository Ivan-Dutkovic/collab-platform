package com.example.collabplatform.repository;

import com.example.collabplatform.entity.UserTenant;
import com.example.collabplatform.entity.UserTenantId;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTenantRepository extends JpaRepository<UserTenant, UserTenantId> {

    boolean existsById(UserTenantId id);

    boolean existsByUser_IdAndTenant_Id(Long userId, Long tenantId);

    Optional<UserTenant> findByUser_IdAndTenant_Id(Long userId, Long tenantId);

    List<UserTenant> findByUserId(Long userId);

    List<UserTenant> findByTenantId(Long tenantId);

    Optional<UserTenant> findByUserIdAndTenantId(Long userId, Long tenantId);

    List<UserTenant> findAllByUser_Id(Long userId);

    List<UserTenant> findAllByTenant_Id(Long tenantId);

    Optional<UserTenant> findByTenant_IdAndUser_Id(Long tenantId, Long userId);
}

