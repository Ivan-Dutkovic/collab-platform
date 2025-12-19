package com.example.collabplatform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TaskItemCreateRequest {
    @Size(max = 255)
    @NotBlank
    private String description;
}
