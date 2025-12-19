package com.example.collabplatform.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @Email @NotBlank @Size(max = 255) private String email;
    @NotBlank @Size(min = 6, max = 64) private String password;
    @NotBlank @Size(max = 255) private String firstName;
    @NotBlank @Size(max = 255) private String lastName;
}
