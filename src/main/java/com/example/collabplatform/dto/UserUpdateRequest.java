package com.example.collabplatform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserUpdateRequest {
    @Email
    @Size(max = 255)
    private String email;
    @Size(max = 255)
    private String firstName;
    @Size(max = 255)
    private String lastName;
}

