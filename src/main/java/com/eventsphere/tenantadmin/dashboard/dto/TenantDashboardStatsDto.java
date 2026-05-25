package com.eventsphere.tenantadmin.dashboard.dto;

public record TenantDashboardStatsDto(
        long registeredStudents,
        long activeOrganizers,
        long upcomingEvents
) {}
