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

    public GetDashboardStatsQueryHandler(UserRepository userRepository,
                                         EventRepository eventRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public TenantDashboardStatsDto handle(UUID tenantId) {
        // Count all registered attendees (students) in the tenant
        long registeredStudents = userRepository.countByTenantIdAndRole(tenantId, Role.ATTENDEE);

        // Count organizers who are ACTIVE in the tenant
        long activeOrganizers = userRepository.countByTenantIdAndRoleAndStatus(
                tenantId, Role.ORGANIZER, UserStatus.ACTIVE);

        // Count upcoming PUBLISHED events in the tenant
        long upcomingEvents = eventRepository.countByTenantIdAndStatusAndEventDateAfter(
                tenantId, EventStatus.PUBLISHED, LocalDateTime.now());

        return new TenantDashboardStatsDto(registeredStudents, activeOrganizers, upcomingEvents);
    }
}
