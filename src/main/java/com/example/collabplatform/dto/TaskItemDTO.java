package com.example.collabplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TaskItemDTO {
    private Long id;
    private String description;
    private Integer position;
    private boolean isCompleted;
    private Long taskId;
}
