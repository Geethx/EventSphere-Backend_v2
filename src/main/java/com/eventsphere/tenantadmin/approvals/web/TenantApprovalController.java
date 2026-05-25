package com.eventsphere.tenantadmin.approvals.web;

import com.eventsphere.tenantadmin.approvals.application.command.ApproveRejectEventCommandHandler;
import com.eventsphere.tenantadmin.approvals.application.command.ApproveRejectOrganizerCommandHandler;
import com.eventsphere.tenantadmin.approvals.application.query.GetPendingEventsQueryHandler;
import com.eventsphere.tenantadmin.approvals.application.query.GetPendingOrganizersQueryHandler;
import com.eventsphere.tenantadmin.approvals.dto.ApprovalDecisionRequest;
import com.eventsphere.tenantadmin.approvals.dto.PendingEventDto;
import com.eventsphere.tenantadmin.approvals.dto.PendingOrganizerDto;
import com.eventsphere.tenantadmin.shared.TenantAdminContextService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Tenant Admin Approval Center — organizer and event approval/rejection.
 */
@RestController
@RequestMapping("/api/v1/tenantadmin/approvals")
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantApprovalController {

    private final TenantAdminContextService contextService;
    private final GetPendingOrganizersQueryHandler getPendingOrganizersHandler;
    private final GetPendingEventsQueryHandler getPendingEventsHandler;
    private final ApproveRejectOrganizerCommandHandler approveRejectOrganizerHandler;
    private final ApproveRejectEventCommandHandler approveRejectEventHandler;

    public TenantApprovalController(
            TenantAdminContextService contextService,
            GetPendingOrganizersQueryHandler getPendingOrganizersHandler,
            GetPendingEventsQueryHandler getPendingEventsHandler,
            ApproveRejectOrganizerCommandHandler approveRejectOrganizerHandler,
            ApproveRejectEventCommandHandler approveRejectEventHandler) {
        this.contextService = contextService;
        this.getPendingOrganizersHandler = getPendingOrganizersHandler;
        this.getPendingEventsHandler = getPendingEventsHandler;
        this.approveRejectOrganizerHandler = approveRejectOrganizerHandler;
        this.approveRejectEventHandler = approveRejectEventHandler;
    }

    /** GET /api/v1/tenantadmin/approvals/organizers */
    @GetMapping("/organizers")
    public ResponseEntity<List<PendingOrganizerDto>> getPendingOrganizers(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return ResponseEntity.ok(getPendingOrganizersHandler.handle(tenantId));
    }

    /** PUT /api/v1/tenantadmin/approvals/organizers/{requestId} */
    @PutMapping("/organizers/{requestId}")
    public ResponseEntity<Void> decideOnOrganizer(
            @PathVariable UUID requestId,
            @Valid @RequestBody ApprovalDecisionRequest request,
            JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        approveRejectOrganizerHandler.handle(requestId, tenantId, request);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/v1/tenantadmin/approvals/events */
    @GetMapping("/events")
    public ResponseEntity<List<PendingEventDto>> getPendingEvents(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return ResponseEntity.ok(getPendingEventsHandler.handle(tenantId));
    }

    /** PUT /api/v1/tenantadmin/approvals/events/{eventId} */
    @PutMapping("/events/{eventId}")
    public ResponseEntity<Void> decideOnEvent(
            @PathVariable UUID eventId,
            @Valid @RequestBody ApprovalDecisionRequest request,
            JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        approveRejectEventHandler.handle(eventId, tenantId, request);
        return ResponseEntity.noContent().build();
    }
}
