package com.example.collabplatform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InviteRequest {
    @NotBlank
    private Long userId;
    @NotBlank
    private Long targetId;
}
