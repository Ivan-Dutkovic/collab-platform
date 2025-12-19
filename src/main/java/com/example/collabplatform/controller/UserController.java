package com.example.collabplatform.controller;

import com.example.collabplatform.config.CustomUserDetails;
import com.example.collabplatform.dto.ChangePasswordRequest;
import com.example.collabplatform.dto.UserDTO;
import com.example.collabplatform.dto.UserUpdateRequest;
import com.example.collabplatform.entity.User;
import com.example.collabplatform.repository.RefreshTokenRepository;
import com.example.collabplatform.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;




    @GetMapping("/{id}")
    @PreAuthorize("authentication.principal.id == #id "
            + "or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        return ResponseEntity.ok(toDTO(user));
    }




    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {

        Long userId = ((CustomUserDetails) authentication.getPrincipal()).getId();
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        return ResponseEntity.ok(toDTO(user));
    }




    @PatchMapping("/{id}")
    @Transactional
    @PreAuthorize("authentication.principal.id == #id "
            + "or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> patchUpdateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request,
            Authentication authentication
    ) {
        Long userId = ((CustomUserDetails) authentication.getPrincipal()).getId();
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        if (StringUtils.hasText(request.getEmail())) {
            if (userRepository.existsByEmail((request.getEmail()))) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already in use");
            } else {
                user.setEmail(request.getEmail());
            }
        }

        if (StringUtils.hasText(request.getFirstName())) {
            user.setFirstName(request.getFirstName());
        }

        if (StringUtils.hasText(request.getLastName())) {
            user.setLastName(request.getLastName());
        }

        userRepository.save(user);

        return ResponseEntity.ok(toDTO(user));
    }

    @PatchMapping("/{id}/password")
    @Transactional
    @PreAuthorize("authentication.principal.id == #id")
    public ResponseEntity<?> changePassword(
            HttpServletRequest httpServletRequest,
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletResponse response
    ) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Current password is incorrect");
        }


        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("New password must be different from the current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        String tokenValue = extractRefreshToken(httpServletRequest);
        if (tokenValue != null) {
            refreshTokenRepository.deleteByToken(tokenValue);
        }

        ResponseCookie clearCookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .build();

        response.addHeader("Set-Cookie", clearCookie.toString());

        return ResponseEntity.ok("Password updated successfully");
    }





    @DeleteMapping("/{id}")
    @PreAuthorize("authentication.principal.id == #id "
            + "or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        userRepository.delete(user);

        return ResponseEntity.ok("User deleted successfully.");
    }




    private UserDTO toDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName()
        );
    }

    private String extractRefreshToken(HttpServletRequest request) {
        if (request.getCookies() == null) return null;

        for (var cookie : request.getCookies()) {
            if ("refreshToken".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
