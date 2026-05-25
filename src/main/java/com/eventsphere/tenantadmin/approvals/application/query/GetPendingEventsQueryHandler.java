package com.eventsphere.tenantadmin.approvals.application.query;

import com.eventsphere.organizer.events.entity.EventStatus;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.tenantadmin.approvals.dto.PendingEventDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * CQRS Query: Lists events pending publication approval for a tenant.
 */
@Service
public class GetPendingEventsQueryHandler {

    private final EventRepository eventRepository;

    public GetPendingEventsQueryHandler(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<PendingEventDto> handle(UUID tenantId) {
        return eventRepository
                .findByTenantIdAndStatus(tenantId, EventStatus.PENDING_APPROVAL)
                .stream()
                .map(e -> new PendingEventDto(
                        e.getId(),
                        e.getTitle(),
                        e.getLocation(),
                        e.getEventDate(),
                        e.getOrganizer() != null ? e.getOrganizer().getOrganizationName() : null,
                        e.getOrganizer() != null ? e.getOrganizer().getContactEmail() : null,
                        e.getCreatedAt()
                ))
                .toList();
    }
}
