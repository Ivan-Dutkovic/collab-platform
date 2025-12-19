package com.example.collabplatform.service;

import com.example.collabplatform.config.CustomUserDetails;
import com.example.collabplatform.entity.User;
import com.example.collabplatform.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository repo) {
        this.userRepository = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));


        return new CustomUserDetails(user.getId(), user.getEmail(), user.getPasswordHash(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
