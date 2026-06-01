package com.eventsphere.organizer.team.dto;

import com.eventsphere.organizer.team.entity.TeamMemberRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for inviting a new team member to an organizer's team.
 */
public record InviteMemberRequest(

        @NotBlank(message = "email is required")
        @Email(message = "must be a valid email")
        String email,

        @NotNull(message = "role is required")
        TeamMemberRole role
) {}
