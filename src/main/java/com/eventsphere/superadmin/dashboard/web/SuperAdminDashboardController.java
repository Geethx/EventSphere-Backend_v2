package com.eventsphere.superadmin.dashboard.web;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.superadmin.dashboard.application.query.DashboardMetricsDto;
import com.eventsphere.superadmin.dashboard.application.query.GetDashboardMetricsQueryHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequestMapping("/api/v1/superadmin/dashboard")
public class SuperAdminDashboardController {

    private final GetDashboardMetricsQueryHandler handler;

    public SuperAdminDashboardController(GetDashboardMetricsQueryHandler handler) {
        this.handler = handler;
    }

    @GetMapping("/metrics")
    public DashboardMetricsDto getMetrics() {
        return handler.handle();
    }
}
