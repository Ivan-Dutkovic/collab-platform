package com.example.collabplatform.entity;

import com.example.collabplatform.entity.User;
import jakarta.persistence.*;

@Entity
@Table(name = "admins")
public class Admin {

    @Id
    private Long userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
}
