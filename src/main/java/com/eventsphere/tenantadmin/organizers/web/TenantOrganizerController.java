package com.eventsphere.tenantadmin.organizers.web;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.service.TeamInvitationService;
import com.eventsphere.tenantadmin.organizers.dto.InviteOrganizerRequest;
import com.eventsphere.tenantadmin.shared.TenantAdminContextService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenantadmin/organizers")
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantOrganizerController {

    private final TenantAdminContextService contextService;
    private final TeamInvitationService teamInvitationService;

    public TenantOrganizerController(
            TenantAdminContextService contextService,
            TeamInvitationService teamInvitationService) {
        this.contextService = contextService;
        this.teamInvitationService = teamInvitationService;
    }

    @PostMapping("/invite")
    public ResponseEntity<Void> inviteOrganizer(
            @Valid @RequestBody InviteOrganizerRequest request,
            JwtAuthenticationToken token) {
        
        UUID tenantId = contextService.resolveTenantId(token);
        UUID inviterId = UUID.fromString(token.getName());
        
        teamInvitationService.inviteTeamMember(request.email(), Role.ORGANIZER, tenantId, inviterId);
        
        return ResponseEntity.ok().build();
    }
}
