package com.example.collabplatform.dto;

import lombok.Data;

@Data
public class CategoryUpdateRequest {
    private String name;
    private Integer position;
}
