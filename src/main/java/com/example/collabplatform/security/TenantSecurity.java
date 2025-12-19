package com.example.collabplatform.security;

import com.example.collabplatform.config.CustomUserDetails;
import com.example.collabplatform.repository.UserTenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component("tenantSecurity")
public class TenantSecurity {

    private final UserTenantRepository userTenantRepository;


    public boolean isMember(Long tenantId, Long userId) {
        if (tenantId == null || userId == null) return false;
        return userTenantRepository.existsByUser_IdAndTenant_Id(userId, tenantId);
    }

    public boolean isMember(Authentication authentication, Long tenantId) {
        if (authentication == null || tenantId == null) return false;

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Long userId = user.getId();

        return userTenantRepository.existsByUser_IdAndTenant_Id(userId, tenantId);
    }


    public boolean isOwner(Long tenantId, Long userId) {
        return userTenantRepository.findByUser_IdAndTenant_Id(userId, tenantId)
                .map(ut -> {
                    String role = ut.getRole();
                    return role != null && (role.equalsIgnoreCase("OWNER"));
                })
                .orElse(false);
    }

    public boolean isOwner(Authentication authentication, Long tenantId) {
        if (authentication == null || tenantId == null) return false;

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Long userId = user.getId();

        return userTenantRepository.findByUser_IdAndTenant_Id(userId, tenantId)
                .map(ut -> "OWNER".equalsIgnoreCase(ut.getRole()))
                .orElse(false);
    }



    public boolean isAdmin(Long tenantId, Long userId) {
        return userTenantRepository.findByUserIdAndTenantId(userId, tenantId)
                .map(userTenant -> "ADMIN".equalsIgnoreCase(userTenant.getRole()))
                .orElse(false);
    }


    public boolean isAdmin(Authentication authentication, Long tenantId) {
        if (authentication == null || tenantId == null) return false;

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Long userId = user.getId();

        return userTenantRepository.findByUser_IdAndTenant_Id(userId, tenantId)
                .map(ut -> "ADMIN".equalsIgnoreCase(ut.getRole()))
                .orElse(false);
    }


    public boolean isSelf(Authentication authentication, Long targetUserId) {
        if (authentication == null || targetUserId == null) return false;

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof CustomUserDetails userDetails)) return false;

        return userDetails.getId().equals(targetUserId);
    }

}
