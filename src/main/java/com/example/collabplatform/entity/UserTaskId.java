package com.example.collabplatform.entity;

import jakarta.persistence.*;
import lombok.*;

@Embeddable
@Data
@NoArgsConstructor @AllArgsConstructor
public class UserTaskId {
    private Long userId;
    private Long taskId;
}

