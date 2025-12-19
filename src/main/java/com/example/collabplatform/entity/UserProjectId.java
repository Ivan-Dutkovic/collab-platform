package com.example.collabplatform.entity;

import jakarta.persistence.*;
import lombok.*;

@Embeddable
@Data
@NoArgsConstructor @AllArgsConstructor
public class UserProjectId {
    private Long userId;
    private Long projectId;
}

