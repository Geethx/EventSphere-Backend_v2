package com.eventsphere.tenantadmin.approvals.application.query;

import com.eventsphere.organizer.events.entity.EventStatus;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.tenantadmin.approvals.dto.PendingEventDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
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
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        return eventRepository
                .findByTenantIdAndStatus(tenantId, EventStatus.PENDING_APPROVAL)
                .stream()
                .map(e -> new PendingEventDto(
                        e.getId(),
                        e.getTitle(),
                        e.getOrganizer() != null ? e.getOrganizer().getOrganizationName() : "Unknown Organizer",
                        e.getCategory() != null ? e.getCategory() : "Event", // Use actual category or fallback
                        e.getEventDate() != null ? e.getEventDate().format(dateFormatter) : "",
                        e.getEventDate() != null ? e.getEventDate().format(timeFormatter) : "",
                        e.getLocation(),
                        e.getTotalCapacity(),
                        e.getStatus().name(),
                        e.getCoverImageUrl(),
                        e.getApprovalDocumentUrl(),
                        "General Audience" // Fallback audience
                ))
                .toList();
    }
}
