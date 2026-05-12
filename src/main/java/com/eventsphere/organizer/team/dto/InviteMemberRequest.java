package com.eventsphere.organizer.team.dto;

import com.eventsphere.organizer.team.entity.TeamMemberRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request body for inviting a new team member to an organizer's team.
 */
public record InviteMemberRequest(

        @NotNull(message = "newUserId is required")
        UUID newUserId,

        @NotNull(message = "role is required")
        TeamMemberRole role
) {}
