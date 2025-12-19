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
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final UserTaskRepository userTaskRepository;
    private final CategoryRepository categoryRepository;
    private final TaskItemRepository taskItemRepository;

    @Transactional
    @PostMapping
    @PreAuthorize("@projectSecurity.isProjectMember(authentication.principal.id, #request.projectId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> createTask(
            @Valid @RequestBody TaskRequest request,
            Authentication auth
    ) {
        Long userId = ((CustomUserDetails) auth.getPrincipal()).getId();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        Project project = projectRepository.findById(request.getProjectId()).orElse(null);
        if (project == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Project not found.");
        }

        Task task = new Task();
        task.setProject(project);
        task.setTitle(request.getTitle());
        if (StringUtils.hasText(request.getDescription())) {
            task.setDescription(request.getDescription());
        }
        task.setStatus("TODO");
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findByProject_IdAndId(request.getProjectId(), request.getCategoryId());
            if (category != null) {
                task.setCategory(category);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid category ID.");
            }
        } else {
            Category defaultCategory = categoryRepository.findFirstByProject_IdOrderByPosition(request.getProjectId());
            if (defaultCategory != null) {
                task.setCategory(defaultCategory);
            }
        }
        Integer maxPos = taskRepository.findMaxPositionByCategoryId((task.getCategory().getId()));
        task.setPosition(maxPos == null ? 1 : maxPos + 1);
        taskRepository.save(task);

        UserTaskId userTaskId = new UserTaskId(userId, task.getId());
        UserTask userTask = new UserTask();
        userTask.setUser(user);
        userTask.setTask(task);
        userTask.setId(userTaskId);
        userTaskRepository.save(userTask);

        return ResponseEntity.ok(new TaskDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCategory().getId(),
                task.getProject().getId()
        ));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> listMyTasks(Authentication auth) {
        Long userId = ((CustomUserDetails) auth.getPrincipal()).getId();

        List<UserTask> userTasks = userTaskRepository.findByUser_Id(userId);
        List<TaskDTO> tasks = userTasks.stream()
                .map(ut -> {
                    Task t = ut.getTask();
                    return new TaskDTO(
                            t.getId(),
                            t.getTitle(),
                            t.getDescription(),
                            t.getStatus(),
                            t.getCategory().getId(),
                            t.getProject().getId()
                    );
                })
                .toList();

        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/by-project/{projectId}")
    @PreAuthorize("@projectSecurity.isProjectMember(authentication.principal.id, #projectId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> listTasksByProject(@PathVariable Long projectId) {

        List<Task> tasks = taskRepository.findAllByProject_IdOrderByCategory_PositionAscPositionAsc(projectId);

        List<TaskDTO> result = tasks.stream()
                .map(t -> new TaskDTO(
                        t.getId(),
                        t.getTitle(),
                        t.getDescription(),
                        t.getStatus(),
                        t.getCategory().getId(),
                        t.getProject().getId()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }


    @GetMapping("by-category/{categoryId}")
    @PreAuthorize("@projectSecurity.isProjectMemberByCategoryId(authentication.principal.id, #categoryId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> listTasksByCategory(@PathVariable Long categoryId) {

        List<Task> tasks = taskRepository.findAllByCategory_IdOrderByPositionAsc(categoryId);

        List<TaskDTO> result = tasks.stream()
                .map(t -> new TaskDTO(
                        t.getId(),
                        t.getTitle(),
                        t.getDescription(),
                        t.getStatus(),
                        t.getCategory().getId(),
                        t.getProject().getId()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }



    
    @GetMapping("/{taskId}")
    @PreAuthorize("@projectSecurity.isProjectMemberByTaskId(authentication.principal.id, #taskId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> getTask(@PathVariable Long taskId) {

        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found.");
        }

        TaskDTO dto = new TaskDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCategory().getId(),
                task.getProject().getId()
        );

        return ResponseEntity.ok(dto);
    }

    
    @Transactional
    @PatchMapping("/{taskId}")
    @PreAuthorize("@projectSecurity.isProjectMemberByTaskId(authentication.principal.id, #taskId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequest request
    ) {

        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found.");
        }

        Long projectId = task.getProject().getId();
        Category oldCategory = task.getCategory();

        if (StringUtils.hasText(request.getTitle())) {
            task.setTitle(request.getTitle());
        }

        if (StringUtils.hasText(request.getDescription())) {
            task.setDescription(request.getDescription());
        }

        if (StringUtils.hasText(request.getStatus())) {
            task.setStatus(request.getStatus());
        }

        Category newCategory = oldCategory;
        boolean categoryChanged = false;

        if (request.getCategoryId() != null) {
            newCategory = categoryRepository.findByProject_IdAndId(projectId, request.getCategoryId());
            if (newCategory == null) {
                return ResponseEntity.badRequest().body("Invalid category ID.");
            }

            if (!newCategory.getId().equals(oldCategory.getId())) {
                categoryChanged = true;
            }
        }

        Integer newPosition = request.getPosition();

        if (categoryChanged) {
            int oldPos = task.getPosition();
            Long oldCatId = oldCategory.getId();
            Long newCatId = newCategory.getId();


            taskRepository.shiftPositionsDown(oldCatId, oldPos);


            task.setCategory(newCategory);


            Integer maxInTarget = taskRepository.findMaxPositionByCategoryId(newCatId);
            int maxTarget = (maxInTarget == null ? 0 : maxInTarget);

            if (newPosition == null) {

                task.setPosition(maxTarget + 1);
            } else {
                if (newPosition < 1 || newPosition > maxTarget + 1) {
                    return ResponseEntity.badRequest().body("Invalid position for target category.");
                }

                taskRepository.shiftPositionsUp(newCatId, newPosition);
                task.setPosition(newPosition);
            }

        } else if (newPosition != null) {

            Long catId = oldCategory.getId();
            Integer maxInCat = taskRepository.findMaxPositionByCategoryId(catId);
            int max = (maxInCat == null ? 0 : maxInCat);

            if (newPosition < 1 || newPosition > max) {
                return ResponseEntity.badRequest().body("Invalid position.");
            }

            int oldPos = task.getPosition();
            if (newPosition != oldPos) {
                if (newPosition < oldPos) {

                    taskRepository.shiftRangeUp(catId, newPosition, oldPos - 1);
                } else {

                    taskRepository.shiftRangeDown(catId, oldPos + 1, newPosition);
                }
                task.setPosition(newPosition);
            }
        }


        taskRepository.save(task);

        TaskDTO dto = new TaskDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCategory().getId(),
                task.getProject().getId()
        );

        return ResponseEntity.ok(dto);
    }

    @Transactional
    @DeleteMapping("/{taskId}")
    @PreAuthorize("@projectSecurity.isProjectMemberByTaskId(authentication.principal.id, #taskId)"
            + " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> deleteTask(@PathVariable Long taskId) {

        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found.");
        }

        Long categoryId = task.getCategory().getId();
        Integer pos = task.getPosition();

        taskRepository.delete(task);

        taskRepository.shiftPositionsDown(categoryId, pos);

        return ResponseEntity.ok("Task deleted successfully.");
    }

    @PostMapping("/{taskId}/items")
    @Transactional
    @PreAuthorize("@projectSecurity.isProjectMemberByTaskId(authentication.principal.id, #taskId) " +
            "or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> createTaskItem(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskItemCreateRequest request
    ) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found.");


        int maxPos = taskItemRepository.findMaxPositionByTaskId(taskId);
        int newPos = maxPos + 1;

        TaskItem item = new TaskItem();
        item.setTask(task);
        item.setDescription(request.getDescription());
        item.setPosition(newPos);
        item.setCompleted(false);

        taskItemRepository.save(item);

        return ResponseEntity.ok(new TaskItemDTO(
                item.getId(),
                item.getDescription(),
                item.getPosition(),
                item.isCompleted(),
                item.getTask().getId())
        );
    }




    @PatchMapping("/{taskId}/items/{itemId}")
    @Transactional
    @PreAuthorize("@projectSecurity.isProjectMemberByTaskId(authentication.principal.id, #taskId) " +
            "or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> updateTaskItem(
            @PathVariable Long taskId,
            @PathVariable Long itemId,
            @Valid @RequestBody TaskItemUpdateRequest request
    ) {
        TaskItem item = taskItemRepository.findById(itemId).orElse(null);
        if (item == null || !item.getTask().getId().equals(taskId))
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task item not found.");

        if (StringUtils.hasText(request.getDescription())){
            item.setDescription(request.getDescription());
        }
        if (request.getPosition() != null){
            int oldPos = item.getPosition();
            int newPos = request.getPosition();
            if (newPos != oldPos){
                int maxPos = taskItemRepository.findMaxPositionByTaskId(taskId);
                if (newPos < 1 || newPos > maxPos){
                    return ResponseEntity.badRequest().body("Position must be between 1 and " + maxPos);
                }
                if (newPos < oldPos){
                    taskItemRepository.shiftRangeUp(taskId, newPos, oldPos - 1);
                } else {
                    taskItemRepository.shiftRangeDown(taskId, oldPos + 1, newPos);
                }
                item.setPosition(newPos);
            }
        }
        if (request.getIsCompleted() != null && !request.getIsCompleted().equals(item.isCompleted())) {
            item.setCompleted(request.getIsCompleted());
        }

        taskItemRepository.save(item);

        return ResponseEntity.ok(new TaskItemDTO(
                item.getId(),
                item.getDescription(),
                item.getPosition(),
                item.isCompleted(),
                item.getTask().getId())
        );
    }




    @DeleteMapping("/{itemId}/items/{taskId}")
    @Transactional
    @PreAuthorize("@projectSecurity.isProjectMemberByTaskId(authentication.principal.id, #taskId) " +
            "or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> deleteTaskItem(
            @PathVariable Long taskId,
            @PathVariable Long itemId
    ) {
        TaskItem item = taskItemRepository.findById(itemId).orElse(null);
        if (item == null || !item.getTask().getId().equals(taskId))
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task item not found.");

        Integer pos = item.getPosition();
        taskItemRepository.delete(item);


        taskItemRepository.shiftPositionsDownAfterDeletion(taskId, pos);

        return ResponseEntity.ok("Task item deleted");
    }




    @GetMapping({"/{taskId}/items"})
    @PreAuthorize("@projectSecurity.isProjectMemberByTaskId(authentication.principal.id, #taskId) " +
            "or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> listTaskItems(@PathVariable Long taskId) {
        List<TaskItem> items = taskItemRepository.findAllByTaskIdOrderByPositionAsc(taskId);
        List<TaskItemDTO> result = items.stream()
                .map(item -> new TaskItemDTO(
                        item.getId(),
                        item.getDescription(),
                        item.getPosition(),
                        item.isCompleted(),
                        item.getTask().getId()
                ))
                .toList();
        return ResponseEntity.ok(result);
    }

}
