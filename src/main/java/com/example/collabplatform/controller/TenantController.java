package com.example.collabplatform.controller;

import com.example.collabplatform.config.CustomUserDetails;
import com.example.collabplatform.dto.*;
import com.example.collabplatform.entity.*;
import com.example.collabplatform.repository.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final UserTenantRepository userTenantRepository;
    private final ProjectRepository projectRepository;
    private final UserProjectRepository userProjectRepository;
    private final UserTaskRepository userTaskRepository;

    @Transactional
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createTenant(@Valid @RequestBody TenantRequest request, Authentication auth) {
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        Long creatorId = userDetails.getId();

        boolean exists = userTenantRepository.findAllByUser_Id(creatorId).stream()
                .map(UserTenant::getTenant)
                .anyMatch(t -> t.getName().equalsIgnoreCase(request.getName()));

        if (exists) {
            return ResponseEntity.badRequest().body("You already have a tenant with this name.");
        }

        Tenant tenant = new Tenant();
        tenant.setName(request.getName());
        tenantRepository.save(tenant);


        User user = userRepository.findById(creatorId).orElseThrow();
        UserTenant ownerLink = new UserTenant(
                new UserTenantId(creatorId, tenant.getId()),
                user,
                tenant,
                "OWNER"
        );
        userTenantRepository.save(ownerLink);

        return ResponseEntity.ok(Map.of(
                "tenantId", tenant.getId(),
                "name", tenant.getName(),
                "ownerId", creatorId
        ));

    }


    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> listMyTenants(Authentication auth) {

        Long userId = ((CustomUserDetails) auth.getPrincipal()).getId();


        List<UserTenant> memberships = userTenantRepository.findAllByUser_Id(userId);


        List<TenantDTO> result = memberships.stream()
                .map(m -> new TenantDTO(m.getTenant().getId(), m.getTenant().getName()))
                .toList();

        return ResponseEntity.ok(result);
    }



    @GetMapping("/{tenantId}/users")
    @PreAuthorize("@tenantSecurity.isMember(authentication, #tenantId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> listUsers(
            @PathVariable Long tenantId
    ) {
        List<UserTenant> memberships = userTenantRepository.findAllByTenant_Id(tenantId);

        List<UserTenantDTO> result = memberships.stream()
                .map(m -> new UserTenantDTO(
                        m.getUser().getId(),
                        m.getUser().getEmail(),
                        m.getRole()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

    @Transactional
    @PostMapping("/{tenantId}/users")
    @PreAuthorize("@adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> addUserToTenant(
            @PathVariable Long tenantId,
            @RequestParam Long userId,
            @RequestParam String role
    ) {

        String normalizedRole = role.trim().toUpperCase();


        if (normalizedRole.equals("OWNER")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cannot assign OWNER role");
        }

        if (!normalizedRole.equals("ADMIN") && !normalizedRole.equals("USER")) {
            return ResponseEntity.badRequest().body("Invalid role. Allowed roles: ADMIN, USER");
        }

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant with id " + tenantId + " not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User with id " + userId + " not found"));


        if (userTenantRepository.existsByUser_IdAndTenant_Id(userId, tenantId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("User is already a member of this tenant");
        }


        UserTenantId key = new UserTenantId(userId, tenantId);
        UserTenant membership = new UserTenant(key, user, tenant, normalizedRole);
        userTenantRepository.save(membership);

        return ResponseEntity.ok("User added to tenant");
    }


    @Transactional
    @DeleteMapping("/{tenantId}/users/{userId}")
    @PreAuthorize(
            "@tenantSecurity.isOwner(authentication, #tenantId) " +
                    "or @tenantSecurity.isAdmin(authentication, #tenantId) " +
                    "or @tenantSecurity.isSelf(authentication, #userId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)"
    )
    public ResponseEntity<?> removeUserFromTenant(
            @PathVariable Long tenantId,
            @PathVariable Long userId,
            Authentication authentication
    ) {

        UserTenant membership = userTenantRepository
                .findByTenant_IdAndUser_Id(tenantId, userId)
                .orElse(null);

        if (membership == null) {
            return ResponseEntity.badRequest().body("User not in tenant");
        }

        String targetRole = membership.getRole().toUpperCase();


        if ("OWNER".equals(targetRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("The tenant owner cannot be removed.");
        }


        Long actingUserId = ((CustomUserDetails) authentication.getPrincipal()).getId();
        UserTenant actingMembership = userTenantRepository
                .findByTenant_IdAndUser_Id(tenantId, actingUserId)
                .orElse(null);

        String actingRole = actingMembership != null
                ? actingMembership.getRole().toUpperCase()
                : null;

        if ("ADMIN".equals(actingRole) && "ADMIN".equals(targetRole) && !actingUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admins cannot remove other admins.");
        }

        userTenantRepository.delete(membership);
        List<Project> tenantProjects = projectRepository.findAllByTenant_Id(tenantId);
        for (Project project : tenantProjects) {
            userProjectRepository.deleteByProject_IdAndUser_Id(project.getId(), userId);
            userTaskRepository.deleteByUserIdAndProjectId(userId, project.getId());
        }
        return ResponseEntity.ok("User removed from tenant");
    }


    @PatchMapping("/{tenantId}/users/{userId}/role")
    @Transactional
    @PreAuthorize("@tenantSecurity.isOwner(authentication, #tenantId) or @tenantSecurity.isAdmin(authentication, #tenantId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> changeUserRole(
            @PathVariable Long tenantId,
            @PathVariable Long userId,
            @RequestParam String role
    ) {
        String normalized = role.trim().toUpperCase();

        if (!normalized.equals("USER") && !normalized.equals("ADMIN")) {
            return ResponseEntity.badRequest().body("Invalid role. Only USER or ADMIN allowed.");
        }

        UserTenant membership = userTenantRepository
                .findByTenant_IdAndUser_Id(tenantId, userId)
                .orElse(null);

        if (membership == null) {
            return ResponseEntity.badRequest().body("User is not part of this tenant");
        }


        if ("OWNER".equalsIgnoreCase(membership.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Cannot change role of the tenant owner");
        }

        membership.setRole(normalized);
        userTenantRepository.save(membership);

        return ResponseEntity.ok("Role updated to: " + normalized);
    }


    @PutMapping("/{tenantId}")
    @Transactional
    @PreAuthorize("@tenantSecurity.isOwner(authentication, #tenantId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> updateTenant(
            @PathVariable Long tenantId,
            @Valid @RequestBody TenantRequest request,
            Authentication auth
    ) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElse(null);

        if (tenant == null) {
            return ResponseEntity.badRequest().body("Tenant not found");
        }


        Long userId = ((CustomUserDetails) auth.getPrincipal()).getId();


        boolean nameExists = userTenantRepository.findAllByUser_Id(userId).stream()
                .map(UserTenant::getTenant)
                .anyMatch(t -> t.getName().equalsIgnoreCase(request.getName()) && !t.getId().equals(tenantId));

        if (nameExists) {
            return ResponseEntity.badRequest().body("You already have a tenant with this name");
        }

        tenant.setName(request.getName());
        tenantRepository.save(tenant);

        return ResponseEntity.ok(new TenantDTO(tenant.getId(), tenant.getName()));
    }

    @Transactional
    @DeleteMapping("/{tenantId}")
    @PreAuthorize("@tenantSecurity.isOwner(authentication, #tenantId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> deleteTenant(@PathVariable Long tenantId) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));


        userTenantRepository.deleteAll(userTenantRepository.findAllByTenant_Id(tenantId));

        tenantRepository.delete(tenant);
        return ResponseEntity.ok("Tenant deleted");
    }

    @GetMapping("/{tenantId}/projects")
    @PreAuthorize("@tenantSecurity.isMember(authentication, #tenantId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> listTenantProjects(@PathVariable Long tenantId) {

        List<Project> projects = projectRepository.findAllByTenant_Id(tenantId);

        List<ProjectDTO> result = projects.stream()
                .map(p -> new ProjectDTO(
                        p.getId(),
                        p.getName(),
                        p.getDescription(),
                        p.getTenant().getId()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }


}
