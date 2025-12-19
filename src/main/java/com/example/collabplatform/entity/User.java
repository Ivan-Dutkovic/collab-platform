package com.example.collabplatform.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class User extends BaseEntity {

    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;

    @OneToMany(mappedBy = "user")
    private List<UserTenant> memberships;
}

