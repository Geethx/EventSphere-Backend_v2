package com.eventsphere.superadmin.dashboard.application.query;

import java.math.BigDecimal;

public record DashboardMetricsDto(
        long activeUniversities,
        long totalTenants,
        long registeredUsers,
        BigDecimal globalPlatformRevenue,
        long tenantOnboardingThisMonth
) {
}
