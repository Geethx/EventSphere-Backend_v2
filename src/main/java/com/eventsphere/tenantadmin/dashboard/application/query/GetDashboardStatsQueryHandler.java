package com.eventsphere.tenantadmin.dashboard.application.query;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.UserStatus;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.organizer.events.entity.EventStatus;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.tenantadmin.dashboard.dto.TenantDashboardStatsDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * CQRS Query: Returns key stats for the Tenant Admin dashboard.
 */
@Service
public class GetDashboardStatsQueryHandler {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final com.eventsphere.organizer.ticketing.repository.BookingRepository bookingRepository;
    private final com.eventsphere.organizer.team.repository.OrganizerRepository organizerRepository;

    public GetDashboardStatsQueryHandler(UserRepository userRepository,
                                         EventRepository eventRepository,
                                         com.eventsphere.organizer.ticketing.repository.BookingRepository bookingRepository,
                                         com.eventsphere.organizer.team.repository.OrganizerRepository organizerRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.organizerRepository = organizerRepository;
    }

    @Transactional(readOnly = true)
    public TenantDashboardStatsDto handle(UUID tenantId) {
        // Count all registered attendees (students) who booked an event in the tenant
        long registeredStudents = bookingRepository.countDistinctPurchasersByTenantId(tenantId);

        // Count organizers who are ACTIVE in the tenant
        long activeOrganizers = userRepository.countByTenantIdAndRoleAndStatus(
                tenantId, Role.ORGANIZER, UserStatus.ACTIVE);

        // Count upcoming PUBLISHED events in the tenant
        long upcomingEvents = eventRepository.countByTenantIdAndStatusAndEventDateAfter(
                tenantId, EventStatus.PUBLISHED, LocalDateTime.now());

        java.util.List<com.eventsphere.tenantadmin.dashboard.dto.RecentActivityDto> recentActivities = new java.util.ArrayList<>();
        
        // Recent Events
        java.util.List<com.eventsphere.organizer.events.entity.Event> recentEvents = eventRepository.findTop5ByTenantIdOrderByCreatedAtDesc(tenantId);
        for (com.eventsphere.organizer.events.entity.Event e : recentEvents) {
            recentActivities.add(new com.eventsphere.tenantadmin.dashboard.dto.RecentActivityDto(
                "EVENT",
                "Event " + e.getStatus().name(),
                e.getTitle(),
                e.getCreatedAt().toString(),
                e.getCreatedAt()
            ));
        }

        // Recent Organizers
        java.util.List<com.eventsphere.organizer.team.entity.Organizer> recentOrgs = organizerRepository.findTop5ByTenantIdOrderByCreatedAtDesc(tenantId);
        for (com.eventsphere.organizer.team.entity.Organizer o : recentOrgs) {
            recentActivities.add(new com.eventsphere.tenantadmin.dashboard.dto.RecentActivityDto(
                "ORGANIZER",
                "New Organizer Registered",
                o.getOrganizationName() != null ? o.getOrganizationName() : "Unknown Organizer",
                o.getCreatedAt().toString(),
                o.getCreatedAt()
            ));
        }

        // Sort by timestamp desc and take top 5
        recentActivities.sort((a, b) -> b.timestamp().compareTo(a.timestamp()));
        if (recentActivities.size() > 5) {
            recentActivities = recentActivities.subList(0, 5);
        }

        return new TenantDashboardStatsDto(registeredStudents, activeOrganizers, upcomingEvents, recentActivities);
    }
}
