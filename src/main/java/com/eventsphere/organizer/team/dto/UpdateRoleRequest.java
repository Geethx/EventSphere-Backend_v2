package com.eventsphere.organizer.team.dto;

import com.eventsphere.organizer.team.entity.TeamMemberRole;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for updating a team member's role.
 */
public record UpdateRoleRequest(

        @NotNull(message = "newRole is required")
        TeamMemberRole newRole
) {}
