package com.example.collabplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TaskUpdateRequest {
    @Size(max = 255)
    private String title;
    @Size(max = 10000)
    private String description;
    @Size(max = 20)
    @Pattern(regexp = "TODO|IN_PROGRESS|DONE", message = "Status must be one of: TODO, IN_PROGRESS, DONE")
    private String status;
    private Long categoryId;
    @Positive
    private Integer position;

}