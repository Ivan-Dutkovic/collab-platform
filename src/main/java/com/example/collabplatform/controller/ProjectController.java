package com.example.collabplatform.controller;

import com.example.collabplatform.config.CustomUserDetails;
import com.example.collabplatform.dto.*;
import com.example.collabplatform.entity.*;
import com.example.collabplatform.repository.*;
import com.example.collabplatform.security.AdminSecurity;
import com.example.collabplatform.security.ProjectSecurity;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final UserProjectRepository userProjectRepository;
    private final UserTenantRepository userTenantRepository;
    private final UserTaskRepository userTaskRepository;
    private final CategoryRepository categoryRepository;
    private final TaskRepository taskRepository;




    @Transactional
    @PostMapping
    @PreAuthorize("@tenantSecurity.isMember(authentication, #request.tenantId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.getId())")
    public ResponseEntity<?> createProject(
            @Valid @RequestBody ProjectCreateRequest request,
            Authentication authentication
    ) {
        Long userId = ((CustomUserDetails) authentication.getPrincipal()).getId();


        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElse(null);

        if (tenant == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Tenant not found");
        }


        User creator = userRepository.findById(userId)
                .orElse(null);

        if (creator == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Creator user not found");
        }


        boolean nameExists = projectRepository.existsByTenantIdAndName(
                tenant.getId(),
                request.getName()
        );

        if (nameExists) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("A project with that name already exists for this tenant");
        }


        Set<Long> memberIds = new HashSet<>(
                Optional.ofNullable(request.getMemberIds()).orElse(List.of())
        );
        memberIds.add(creator.getId());


        List<User> members = userRepository.findAllById(memberIds);

        if (members.size() != memberIds.size()) {
            return ResponseEntity.badRequest().body("One or more users do not exist");
        }


        List<Long> invalidTenantMembers = members.stream()
                .filter(u -> !userTenantRepository.existsByUser_IdAndTenant_Id(u.getId(), tenant.getId()))
                .map(User::getId)
                .toList();

        if (!invalidTenantMembers.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    "These users are not part of tenant " + tenant.getName() + ": " + invalidTenantMembers
            );
        }




        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setTenant(tenant);
        project.setCreatedBy(creator);
        projectRepository.save(project);

        Category defaultCategory = new Category();
        defaultCategory.setName("Uncategorized");
        defaultCategory.setPosition(0);
        defaultCategory.setProject(project);
        categoryRepository.save(defaultCategory);


        for (User u : members) {
            UserProject link = new UserProject(
                    new UserProjectId(u.getId(), project.getId()),
                    project,
                    u
            );
            userProjectRepository.save(link);
        }


        return ResponseEntity.ok(new ProjectDTO(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getTenant().getId()
        ));
    }




    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> listMyProjects(Authentication auth) {

        Long userId = ((CustomUserDetails) auth.getPrincipal()).getId();

        List<Project> myProjects = userProjectRepository.findAllByUser_Id(userId)
                .stream()
                .map(UserProject::getProject)
                .toList();

        List<ProjectDTO> projectDTOs = myProjects.stream().map(project -> new ProjectDTO(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getTenant().getId()
        )).toList();

        return ResponseEntity.ok(projectDTOs);
    }




    @GetMapping("/{projectId}")
    @PreAuthorize("@projectSecurity.isProjectMember(authentication, #projectId) " +
            "or @projectSecurity.isTenantAdminOrOwner(authentication, #projectId) " +
            "or @projectSecurity.isProjectCreator(authentication, #projectId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> getProjectDetails(
            @PathVariable Long projectId
    ) {
        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        return ResponseEntity.ok(new ProjectDTO(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getTenant().getId()
        ));
    }





    @Transactional
    @PatchMapping("/{projectId}")
    @PreAuthorize("@projectSecurity.isProjectCreator(authentication, #projectId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectUpdateRequest request
    ) {
        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }


        if (StringUtils.hasText(request.getName())) {
            boolean nameExists = projectRepository.existsByTenantIdAndName(
                    project.getTenant().getId(),
                    request.getName()
            );

            if (!request.getName().equals(project.getName()) && nameExists) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("A project with that name already exists for this tenant");
            }
            project.setName(request.getName());
        }


        if (StringUtils.hasText(request.getDescription())) {
            project.setDescription(request.getDescription());
        }

        projectRepository.save(project);

        return ResponseEntity.ok(new ProjectDTO(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getTenant().getId()
        ));
    }





    @Transactional
    @DeleteMapping("/{projectId}")
    @PreAuthorize("@projectSecurity.isProjectCreator(authentication, #projectId)" + " or @projectSecurity.isTenantAdminOrOwner(authentication, #projectId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> deleteProject(@PathVariable Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        projectRepository.delete(project);

        return ResponseEntity.ok("Project deleted");
    }




    @GetMapping("/{projectId}/users")
    @PreAuthorize("@projectSecurity.isProjectMember(authentication, #projectId) " +
            "or @projectSecurity.isTenantAdminOrOwner(authentication, #projectId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> listProjectUsers(@PathVariable Long projectId) {

        List<UserProject> memberships = userProjectRepository.findAllByProject_Id(projectId);

        List<UserDTO> users = memberships.stream().map(m ->
                new UserDTO(
                        m.getUser().getId(),
                        m.getUser().getEmail(),
                        m.getUser().getFirstName(),
                        m.getUser().getLastName()
                )
        ).toList();

        return ResponseEntity.ok(users);
    }




    @Transactional
    @PostMapping("/{projectId}/users")
    @PreAuthorize("@projectSecurity.isTenantAdminOrOwner(authentication, #projectId)" + " or @projectSecurity.isProjectCreator(authentication, #projectId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> addUserToProject(
            @PathVariable Long projectId,
            @RequestParam Long userId
    ) {

        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        User user = userRepository.findById(userId)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        boolean existsInProject = userProjectRepository.existsByProject_IdAndUser_Id(projectId, userId);
        boolean belongsToTenant = userTenantRepository.existsByUser_IdAndTenant_Id(
                userId,
                project.getTenant().getId()
        );

        if (existsInProject) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("User already in project");
        }

        if (!belongsToTenant) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("User does not belong to the project's tenant");
        }

        UserProject link = new UserProject(
                new UserProjectId(userId, projectId),
                project,
                user
        );
        userProjectRepository.save(link);

        return ResponseEntity.ok("User added to project");
    }




    @Transactional
    @DeleteMapping("/{projectId}/users/{userId}")
    @PreAuthorize("@projectSecurity.isProjectCreator(authentication, #projectId) " +
            "or @projectSecurity.isTenantAdminOrOwner(authentication, #projectId) " +
            "or @projectSecurity.isSelf(authentication, #userId)" + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> removeUserFromProject(
            @PathVariable Long projectId,
            @PathVariable Long userId
    ) {

        UserProject membership = userProjectRepository
                .findByProject_IdAndUser_Id(projectId, userId)
                .orElse(null);

        if (membership == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("User is not in this project");
        }


        Project project = membership.getProject();
        if (project.getCreatedBy().getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Cannot remove project creator");
        }

        userProjectRepository.delete(membership);
        userTaskRepository.deleteByUserIdAndProjectId(userId, projectId);

        return ResponseEntity.ok("User removed from project");
    }

    @PostMapping("/{projectId}/categories")
    @Transactional
    @PreAuthorize("@projectSecurity.isProjectMember(authentication.principal.id, #projectId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> createCategory(
            @PathVariable Long projectId,
            @Valid @RequestBody CategoryCreateRequest request
    ) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Project not found.");
        }

        if (request.getPosition() == 0) {
            return ResponseEntity.badRequest().body("Position 0 is reserved and cannot be used.");
        }

        List<Category> categories = categoryRepository.findByProjectIdOrderByPositionAsc(projectId);

        int maxPos = categories.size();
        int newPos = request.getPosition();
        if (newPos > maxPos + 1) {
            return ResponseEntity.badRequest().body("Position must be between 1 and " + (maxPos + 1));
        }

        for (Category c : categories) {
            if (c.getPosition() >= newPos) {
                c.setPosition(c.getPosition() + 1);
            }
        }
        categoryRepository.saveAll(categories);

        Category cat = new Category();
        cat.setName(request.getName());
        cat.setPosition(newPos);
        cat.setProject(project);

        categoryRepository.save(cat);

        return ResponseEntity.ok(
                new CategoryDTO(cat.getId(), cat.getName(), cat.getPosition())
        );
    }

    @PatchMapping("/{projectId}/categories/{categoryId}")
    @Transactional
    @PreAuthorize("@projectSecurity.isProjectMember(authentication.principal.id, #projectId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> updateCategory(
            @PathVariable Long projectId,
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryUpdateRequest request
    )
    {
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Category not found.");
        }
        if (!category.getProject().getId().equals(projectId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Category does not belong to this project.");
        }


        if (category.getPosition() == 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("The Uncategorized category cannot be renamed or moved.");
        }

        boolean updated = false;


        if (StringUtils.hasText(request.getName())) {
            category.setName(request.getName());
            updated = true;
        }


        if (request.getPosition() != null) {
            if (request.getPosition() < 1) {
                return ResponseEntity.badRequest().body("Position must be >= 1. Position 0 is reserved.");
            }

            int oldPos = category.getPosition();
            int newPos = request.getPosition();

            List<Category> categories =
                    categoryRepository.findByProjectIdOrderByPositionAsc(category.getProject().getId());
            categories.removeIf(c -> c.getPosition() == 0);

            int maxPos = categories.size();
            if (newPos > maxPos) newPos = maxPos;

            if (newPos != oldPos) {

                if (newPos < oldPos) {
                    for (Category c : categories) {
                        if (c.getPosition() >= newPos && c.getPosition() < oldPos) {
                            c.setPosition(c.getPosition() + 1);
                        }
                    }
                } else {
                    for (Category c : categories) {
                        if (c.getPosition() <= newPos && c.getPosition() > oldPos) {
                            c.setPosition(c.getPosition() - 1);
                        }
                    }
                }

                category.setPosition(newPos);
                categoryRepository.saveAll(categories);
            }

            updated = true;
        }

        if (updated) categoryRepository.save(category);

        return ResponseEntity.ok(
                new CategoryDTO(category.getId(), category.getName(), category.getPosition())
        );
    }

    @DeleteMapping("/{projectId}/categories/{categoryId}")
    @Transactional
    @PreAuthorize("@projectSecurity.isProjectMember(authentication.principal.id, #projectId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> deleteCategory(@PathVariable Long categoryId, @PathVariable Long projectId) {

        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Category not found.");
        }
        if (!category.getProject().getId().equals(projectId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Category does not belong to this project.");
        }

        if (category.getPosition() == 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("The Uncategorized category cannot be deleted.");
        }

        int deletedPos = category.getPosition();
        categoryRepository.delete(category);


        List<Category> categories =
                categoryRepository.findByProjectIdOrderByPositionAsc(projectId);

        for (Category c : categories) {
            if (c.getPosition() > deletedPos) {
                c.setPosition(c.getPosition() - 1);
            }
        }

        categoryRepository.saveAll(categories);

        return ResponseEntity.ok("Category and connected tasks deleted.");
    }





}
