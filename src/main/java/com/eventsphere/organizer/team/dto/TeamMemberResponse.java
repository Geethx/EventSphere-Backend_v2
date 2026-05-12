package com.eventsphere.organizer.team.dto;

import com.eventsphere.organizer.team.entity.TeamMember;
import com.eventsphere.organizer.team.entity.TeamMemberRole;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of a TeamMember — safe to serialise to JSON without
 * triggering lazy-load cycles.
 */
public record TeamMemberResponse(
        UUID id,
        UUID organizerId,
        UUID userId,
        TeamMemberRole role,
        UUID invitedById,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TeamMemberResponse from(TeamMember m) {
        return new TeamMemberResponse(
                m.getId(),
                m.getOrganizer().getId(),
                m.getUserId(),
                m.getRole(),
                m.getInvitedBy() != null ? m.getInvitedBy().getId() : null,
                m.getCreatedAt(),
                m.getUpdatedAt()
        );
    }
}
