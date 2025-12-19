package com.example.collabplatform.security;

import com.example.collabplatform.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminSecurity {

    private final AdminRepository adminRepository;


    public boolean isGlobalAdmin(Long userId) {
        return adminRepository.existsByUserId(userId);
    }
}
