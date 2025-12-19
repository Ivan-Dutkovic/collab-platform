package com.example.collabplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class TaskDetailsDTO {
    private Long id;
    private String title;
    private String description;
    private String status;
    private Long projectId;
    private Long categoryId;
    private String categoryName;
    private List<Long> assignedUsers;
    private List<TaskItemDTO> taskItems;
}
