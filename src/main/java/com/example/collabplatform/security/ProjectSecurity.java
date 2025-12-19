package com.example.collabplatform.security;

import com.example.collabplatform.config.CustomUserDetails;
import com.example.collabplatform.entity.Category;
import com.example.collabplatform.entity.Project;
import com.example.collabplatform.entity.Task;
import com.example.collabplatform.entity.UserTenant;
import com.example.collabplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectSecurity {

    private final ProjectRepository projectRepository;
    private final UserProjectRepository projectUserRepository;
    private final UserTenantRepository userTenantRepository;
    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;

    
    private Long getUserId(Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) return null;
        return ((CustomUserDetails) auth.getPrincipal()).getId();
    }

    
    public boolean isProjectCreator(Authentication authentication, Long projectId) {
        Long userId = getUserId(authentication);
        if (userId == null) return false;

        return projectRepository.findById(projectId)
                .map(project -> project.getCreatedBy().getId().equals(userId))
                .orElse(false);
    }

    
    public boolean isProjectMember(Authentication authentication, Long projectId) {
        Long userId = getUserId(authentication);
        if (userId == null) return false;


        return projectUserRepository.existsByProject_IdAndUser_Id(projectId, userId);
    }

    public boolean isProjectMember(Long userId, Long projectId) {
        return projectUserRepository.existsByProject_IdAndUser_Id(projectId, userId);
    }

    
    public boolean isTenantAdminOrOwner(Authentication authentication, Long projectId) {
        Long userId = getUserId(authentication);
        if (userId == null) return false;

        return projectRepository.findById(projectId)
                .map(Project::getTenant)
                .flatMap(tenant ->
                        userTenantRepository.findByUser_IdAndTenant_Id(userId, tenant.getId())
                )
                .map(UserTenant::getRole)
                .map(role -> role.equalsIgnoreCase("OWNER") || role.equalsIgnoreCase("ADMIN"))
                .orElse(false);
    }

    public boolean isSelf(Authentication authentication, Long targetUserId) {
        if (authentication == null || targetUserId == null) return false;

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof CustomUserDetails userDetails)) return false;

        return userDetails.getId().equals(targetUserId);
    }

    public boolean isProjectMemberByTaskId(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null || task.getProject() == null) {
            return false;
        }

        Long projectId = task.getProject().getId();
        return isProjectMember(userId, projectId);
    }

    public String isProjectMemberByCategoryId(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null || category.getProject() == null) {
            return "false";
        }
        Long projectId = category.getProject().getId();
        return isProjectMember(userId, projectId) ? "true" : "false";
    }
}
