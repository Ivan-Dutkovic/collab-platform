package com.example.collabplatform.repository;

import com.example.collabplatform.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TenantRepository extends JpaRepository<Tenant, Long> {

    @Query("SELECT ut.tenant FROM UserTenant ut WHERE ut.user.id = :userId")
    List<Tenant> findAllByUserId(@Param("userId") Long userId);
}

