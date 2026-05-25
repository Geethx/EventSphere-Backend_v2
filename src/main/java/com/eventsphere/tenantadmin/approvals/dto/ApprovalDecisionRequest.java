package com.eventsphere.tenantadmin.approvals.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ApprovalDecisionRequest(
        @NotNull
        @Pattern(regexp = "APPROVED|REJECTED", message = "decision must be APPROVED or REJECTED")
        String decision,

        String reason
) {}
