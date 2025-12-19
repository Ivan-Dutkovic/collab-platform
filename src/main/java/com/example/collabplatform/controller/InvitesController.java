package com.example.collabplatform.controller;

import com.example.collabplatform.config.CustomUserDetails;
import com.example.collabplatform.dto.InviteRequest;
import com.example.collabplatform.entity.*;
import com.example.collabplatform.repository.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/invites")
@RequiredArgsConstructor
public class InvitesController {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final UserTenantRepository userTenantRepository;
    private final TenantInviteRepository tenantInviteRepository;




    @PostMapping("/tenant")
    @Transactional
    @PreAuthorize("@tenantSecurity.isAdmin(authentication.principal.id, #request.targetId)" +
            " or @tenantSecurity.isOwner(authentication.principal.id, #request.targetId)" +
            " or @adminSecurity.isGlobalAdmin(authentication.principal.id)")
    public ResponseEntity<String> sendTenantInvite(
            @Valid @RequestBody InviteRequest request,
            Authentication auth
    ) {
        if (request == null || request.getUserId() == null) {
            return ResponseEntity.badRequest().body("Invalid invite request.");
        }


        Tenant tenant = tenantRepository.findById(request.getTargetId())
                .orElse(null);

        if (tenant == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tenant not found.");
        }


        User invitedUser = userRepository.findById(request.getUserId())
                .orElse(null);

        if (invitedUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invited user not found.");
        }

        Long inviterId = ((CustomUserDetails) auth.getPrincipal()).getId();
        User invitedByUser = userRepository.findById(inviterId)
                .orElse(null);


        boolean alreadyMember = userTenantRepository.existsByUser_IdAndTenant_Id(
                request.getUserId(), request.getTargetId()
        );
        if (alreadyMember) {
            return ResponseEntity.badRequest().body("User is already a member of this tenant.");
        }

        TenantInvite invite = new TenantInvite();
        invite.setTenant(tenant);
        invite.setInvitedUser(invitedUser);
        invite.setInvitedByUser(invitedByUser);

        tenantInviteRepository.save(invite);

        return ResponseEntity.ok("Invite sent successfully.");
    }




    @PostMapping("/tenant/accept")
    @Transactional
    public ResponseEntity<String> acceptTenantInvite(
            @RequestParam Long inviteId,
            Authentication authentication
    ) {
        TenantInvite invite = tenantInviteRepository.findById(inviteId).orElse(null);
        if (invite == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invite not found.");

        if (invite.getExpiresAt().isBefore(LocalDateTime.now())){
            return ResponseEntity.status(HttpStatus.GONE).body("This invite has expired.");
        }

        Long userId = ((CustomUserDetails) authentication.getPrincipal()).getId();
        if (!invite.getInvitedUser().getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("This invite is not for your user account.");
        }

        if (!userTenantRepository.existsByUser_IdAndTenant_Id(userId, invite.getTenant().getId())) {
            UserTenant membership = new UserTenant();
            membership.setId(new UserTenantId(userId, invite.getTenant().getId()));
            membership.setUser(invite.getInvitedUser());
            membership.setTenant(invite.getTenant());
            membership.setRole("USER");
            userTenantRepository.save(membership);
        }

        tenantInviteRepository.delete(invite);
        return ResponseEntity.ok("You have successfully joined the tenant.");
    }

}
