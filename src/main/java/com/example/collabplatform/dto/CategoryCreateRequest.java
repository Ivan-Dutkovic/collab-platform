package com.example.collabplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CategoryCreateRequest {
    @NotBlank
    private String name;
    @Positive
    @NotNull
    private Integer position;
}
