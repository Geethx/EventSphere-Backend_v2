package com.eventsphere.tenantadmin.disputes.web;

import com.eventsphere.tenantadmin.disputes.application.command.SendDisputeWarningCommandHandler;
import com.eventsphere.tenantadmin.disputes.application.command.UpdateDisputeStatusCommandHandler;
import com.eventsphere.tenantadmin.disputes.application.query.GetDisputesQueryHandler;
import com.eventsphere.tenantadmin.disputes.dto.DisputeDto;
import com.eventsphere.tenantadmin.disputes.dto.UpdateDisputeStatusRequest;
import com.eventsphere.tenantadmin.shared.TenantAdminContextService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Tenant Admin Dispute Resolution — view and action on organizer disputes.
 */
@RestController
@RequestMapping("/api/v1/tenantadmin/disputes")
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantDisputeController {

    private final TenantAdminContextService contextService;
    private final GetDisputesQueryHandler getDisputesHandler;
    private final UpdateDisputeStatusCommandHandler updateStatusHandler;
    private final SendDisputeWarningCommandHandler sendWarningHandler;

    public TenantDisputeController(
            TenantAdminContextService contextService,
            GetDisputesQueryHandler getDisputesHandler,
            UpdateDisputeStatusCommandHandler updateStatusHandler,
            SendDisputeWarningCommandHandler sendWarningHandler) {
        this.contextService = contextService;
        this.getDisputesHandler = getDisputesHandler;
        this.updateStatusHandler = updateStatusHandler;
        this.sendWarningHandler = sendWarningHandler;
    }

    /** GET /api/v1/tenantadmin/disputes */
    @GetMapping
    public ResponseEntity<List<DisputeDto>> getDisputes(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return ResponseEntity.ok(getDisputesHandler.handle(tenantId));
    }

    /** PATCH /api/v1/tenantadmin/disputes/{disputeId}/status */
    @PatchMapping("/{disputeId}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable UUID disputeId,
            @Valid @RequestBody UpdateDisputeStatusRequest request,
            JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        updateStatusHandler.handle(disputeId, tenantId, request);
        return ResponseEntity.noContent().build();
    }

    /** POST /api/v1/tenantadmin/disputes/{disputeId}/send-warning */
    @PostMapping("/{disputeId}/send-warning")
    public ResponseEntity<Void> sendWarning(
            @PathVariable UUID disputeId,
            JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        sendWarningHandler.handle(disputeId, tenantId);
        return ResponseEntity.noContent().build();
    }
}
