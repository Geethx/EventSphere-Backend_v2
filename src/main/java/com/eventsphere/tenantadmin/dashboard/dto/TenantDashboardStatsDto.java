package com.eventsphere.tenantadmin.dashboard.dto;

public record TenantDashboardStatsDto(
        long registeredStudents,
        long activeOrganizers,
        long upcomingEventsCount,
        java.util.List<RecentActivityDto> recentActivities
) {}
