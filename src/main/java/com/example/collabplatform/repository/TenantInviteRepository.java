package com.example.collabplatform.repository;

import com.example.collabplatform.entity.TenantInvite;
import com.example.collabplatform.entity.UserTenant;
import com.example.collabplatform.entity.UserTenantId;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TenantInviteRepository extends JpaRepository<TenantInvite, Long> {

    boolean existsByInvitedUser_IdAndTenant_Id(Long invitedUserId, Long tenantId);
}