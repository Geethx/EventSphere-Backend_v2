package com.eventsphere.tenantadmin.disputes.dto;

import com.eventsphere.tenantadmin.disputes.entity.TargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SubmitDisputeRequest(
        @NotNull(message = "Target ID is required")
        UUID targetId,

        @NotNull(message = "Target Type is required")
        TargetType targetType,

        @NotNull(message = "Tenant ID is required")
        UUID tenantId,

        UUID reporterId,

        @NotBlank(message = "Reason is required")
        String reason,

        String description
) {}
