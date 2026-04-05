package com.eventsphere.identity.controller;

import com.eventsphere.identity.dto.TeamInviteRequestDto;
import com.eventsphere.identity.dto.TeamInviteResponseDto;
import com.eventsphere.identity.service.TeamInvitationService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/identity/tenants/{tenantId}/team-invitations")
@Validated
public class TeamInvitationController {

    private final TeamInvitationService teamInvitationService;

    public TeamInvitationController(TeamInvitationService teamInvitationService) {
        this.teamInvitationService = teamInvitationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'SUPER_ADMIN')")
    public TeamInviteResponseDto invite(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID tenantId,
            @Valid @RequestBody TeamInviteRequestDto body) {
        UUID inviterId = parseUuid(jwt.getSubject(), "Invalid JWT subject");
        UUID invitedId =
                teamInvitationService.inviteTeamMember(body.email(), body.role(), tenantId, inviterId);
        return new TeamInviteResponseDto(
                invitedId,
                body.email().trim().toLowerCase(),
                "Invitation sent via Supabase; user is PENDING until they complete signup.");
    }

    private static UUID parseUuid(String raw, String message) {
        if (raw == null || raw.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, message, ex);
        }
    }
}
