package com.eventsphere.tenantadmin.disputes.dto;

import com.eventsphere.tenantadmin.disputes.entity.DisputeStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateDisputeStatusRequest(
        @NotNull DisputeStatus status
) {}
