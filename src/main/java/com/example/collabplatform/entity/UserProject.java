package com.example.collabplatform.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_project")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class UserProject {

    @EmbeddedId
    private UserProjectId id;

    @ManyToOne
    @MapsId("projectId")
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;
}
