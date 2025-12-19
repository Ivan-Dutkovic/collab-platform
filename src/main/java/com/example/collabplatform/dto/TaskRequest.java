package com.example.collabplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TaskRequest {
    @NotBlank
    @Size(max = 255)
    private String title;
    @Size(max = 10000)
    private String description;
    @NotNull
    @Positive
    private Long projectId;
    private Long categoryId;
    @Positive
    private Integer position;
}
