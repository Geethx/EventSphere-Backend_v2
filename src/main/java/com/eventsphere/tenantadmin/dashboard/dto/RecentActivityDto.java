package com.eventsphere.tenantadmin.dashboard.dto;

public record RecentActivityDto(
        String type,
        String title,
        String subtitle,
        String timeAgo,
        java.time.LocalDateTime timestamp
) {}
