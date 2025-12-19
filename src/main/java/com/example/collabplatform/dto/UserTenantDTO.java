package com.example.collabplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserTenantDTO {
    private Long id;
    private String email;
    private String role;
}
