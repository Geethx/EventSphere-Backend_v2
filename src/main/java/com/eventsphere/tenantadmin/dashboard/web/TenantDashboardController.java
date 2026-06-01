package com.eventsphere.tenantadmin.dashboard.web;

import com.eventsphere.tenantadmin.dashboard.application.query.GetDashboardStatsQueryHandler;
import com.eventsphere.tenantadmin.dashboard.application.query.GetTicketSalesQueryHandler;
import com.eventsphere.tenantadmin.dashboard.dto.TenantDashboardStatsDto;
import com.eventsphere.tenantadmin.dashboard.dto.TicketSalesDataPointDto;
import com.eventsphere.organizer.events.dto.EventResponse;
import com.eventsphere.organizer.events.service.EventQueryService;
import com.eventsphere.tenantadmin.shared.TenantAdminContextService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Tenant Admin Dashboard — aggregate statistics and ticket-sales chart data.
 */
@RestController
@RequestMapping("/api/v1/tenantadmin/dashboard")
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantDashboardController {

    private final TenantAdminContextService contextService;
    private final GetDashboardStatsQueryHandler statsQueryHandler;
    private final GetTicketSalesQueryHandler ticketSalesQueryHandler;
    private final EventQueryService eventQueryService;

    public TenantDashboardController(
            TenantAdminContextService contextService,
            GetDashboardStatsQueryHandler statsQueryHandler,
            GetTicketSalesQueryHandler ticketSalesQueryHandler,
            EventQueryService eventQueryService) {
        this.contextService = contextService;
        this.statsQueryHandler = statsQueryHandler;
        this.ticketSalesQueryHandler = ticketSalesQueryHandler;
        this.eventQueryService = eventQueryService;
    }

    /**
     * GET /api/v1/tenantadmin/dashboard/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<TenantDashboardStatsDto> getStats(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return ResponseEntity.ok(statsQueryHandler.handle(tenantId));
    }

    /**
     * GET /api/v1/tenantadmin/dashboard/ticket-sales
     */
    @GetMapping("/ticket-sales")
    public ResponseEntity<List<TicketSalesDataPointDto>> getTicketSales(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return ResponseEntity.ok(ticketSalesQueryHandler.handle(tenantId));
    }

    /**
     * GET /api/v1/tenantadmin/dashboard/events
     */
    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getEvents(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return ResponseEntity.ok(eventQueryService.listByTenant(tenantId));
    }
}
