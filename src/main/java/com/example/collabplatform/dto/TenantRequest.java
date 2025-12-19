package com.example.collabplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TenantRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
}
