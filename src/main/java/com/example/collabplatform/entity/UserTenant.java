package com.example.collabplatform.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_tenant")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class UserTenant{

    @EmbeddedId
    private UserTenantId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @MapsId("tenantId")
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    private String role;
}
