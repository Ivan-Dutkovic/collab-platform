package com.example.collabplatform.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Data
@NoArgsConstructor @AllArgsConstructor
@Embeddable
public class UserTenantId {
    private Long userId;
    private Long tenantId;
}
