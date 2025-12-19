package com.example.collabplatform.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tenants")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Tenant extends BaseEntity {
    private String name;

    @OneToMany(mappedBy = "tenant")
    private List<UserTenant> memberships;
}

