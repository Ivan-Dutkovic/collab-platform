package com.example.collabplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ProjectUpdateRequest {
    @Size(max = 255)
    private String name;
    @Size(max = 10000)
    private String description;
}
