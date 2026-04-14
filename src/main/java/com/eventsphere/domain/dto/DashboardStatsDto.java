package com.eventsphere.domain.dto;

public record DashboardStatsDto(
    long registeredStudents,
    long activeOrganizers,
    long upcomingEvents,
    java.util.List<SalesDataDto> salesData
) {}
