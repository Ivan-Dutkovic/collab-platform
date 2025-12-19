package com.example.collabplatform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TaskItemUpdateRequest {
    @Size(max = 255)
    private String description;
    private Boolean isCompleted;
    private Integer position;
}
