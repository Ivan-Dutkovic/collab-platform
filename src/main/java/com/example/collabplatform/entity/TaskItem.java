package com.example.collabplatform.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "task_items")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class TaskItem extends BaseEntity{

    private String description;
    private boolean isCompleted;
    @Column(nullable = false)
    private Integer position;

    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;
}

