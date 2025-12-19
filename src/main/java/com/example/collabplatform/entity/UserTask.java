package com.example.collabplatform.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_task")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class UserTask {

    @EmbeddedId
    private UserTaskId id;

    @ManyToOne
    @MapsId("taskId")
    @JoinColumn(name = "task_id")
    private Task task;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;
}

