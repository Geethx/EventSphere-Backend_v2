package com.eventsphere.organizer.team.controller;

import com.eventsphere.organizer.team.dto.InviteMemberRequest;
import com.eventsphere.organizer.team.dto.TeamMemberResponse;
import com.eventsphere.organizer.team.dto.UpdateRoleRequest;
import com.eventsphere.organizer.team.service.TeamCommandService;
import com.eventsphere.organizer.team.service.TeamQueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST endpoints for team management within an organizer's account.
 * All operations require a valid Supabase JWT and the caller must be
 * a member of the target organization.
 */
@RestController
@RequestMapping("/api/v1/organizers/{organizerId}/team/members")
@PreAuthorize("hasRole('ORGANIZER') or hasRole('CO_ORGANIZER')")
public class TeamController {

    private final TeamCommandService teamCommandService;
    private final TeamQueryService teamQueryService;

    public TeamController(TeamCommandService teamCommandService,
                          TeamQueryService teamQueryService) {
        this.teamCommandService = teamCommandService;
        this.teamQueryService = teamQueryService;
    }

    // ─── Query ────────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<TeamMemberResponse>> listMembers(
            @PathVariable UUID organizerId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID currentUserId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(teamQueryService.listMembers(organizerId, currentUserId));
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<TeamMemberResponse> getMember(
            @PathVariable UUID organizerId,
            @PathVariable UUID memberId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID currentUserId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(teamQueryService.getMember(organizerId, memberId, currentUserId));
    }

    // ─── Commands ─────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<TeamMemberResponse> inviteMember(
            @PathVariable UUID organizerId,
            @RequestBody @Valid InviteMemberRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID currentUserId = UUID.fromString(jwt.getSubject());
        TeamMemberResponse response = teamCommandService.inviteMember(
                organizerId, currentUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{memberId}/role")
    public ResponseEntity<TeamMemberResponse> updateMemberRole(
            @PathVariable UUID organizerId,
            @PathVariable UUID memberId,
            @RequestBody @Valid UpdateRoleRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID currentUserId = UUID.fromString(jwt.getSubject());
        TeamMemberResponse response = teamCommandService.updateMemberRole(
                organizerId, currentUserId, memberId, request.newRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable UUID organizerId,
            @PathVariable UUID memberId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID currentUserId = UUID.fromString(jwt.getSubject());
        teamCommandService.removeMember(organizerId, currentUserId, memberId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{memberId}/resend-invite")
    public ResponseEntity<Void> resendInvite(
            @PathVariable UUID organizerId,
            @PathVariable UUID memberId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID currentUserId = UUID.fromString(jwt.getSubject());
        teamCommandService.resendInvite(organizerId, currentUserId, memberId);
        return ResponseEntity.noContent().build();
    }
}

