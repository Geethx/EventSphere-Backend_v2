package com.eventsphere.tenantadmin.approvals.application.command;

import com.eventsphere.notifications.entity.NotificationType;
import com.eventsphere.notifications.service.NotificationService;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.entity.EventStatus;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.tenantadmin.approvals.dto.ApprovalDecisionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Command: Approves or rejects an event publication request.
 * <ul>
 *   <li>APPROVED → EventStatus = PUBLISHED</li>
 *   <li>REJECTED  → EventStatus = REJECTED</li>
 * </ul>
 */
@Service
public class ApproveRejectEventCommandHandler {

    private final EventRepository eventRepository;
    private final NotificationService notificationService;

    public ApproveRejectEventCommandHandler(EventRepository eventRepository,
                                            NotificationService notificationService) {
        this.eventRepository = eventRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void handle(UUID eventId, UUID tenantId, ApprovalDecisionRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        // Enforce tenant isolation
        if (!tenantId.equals(event.getTenantId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This event does not belong to your tenant");
        }

        if (event.getStatus() != EventStatus.PENDING_APPROVAL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Event is not in PENDING_APPROVAL state");
        }

        boolean approved = "APPROVED".equalsIgnoreCase(request.decision());
        event.setStatus(approved ? EventStatus.PUBLISHED : EventStatus.REJECTED);
        eventRepository.save(event);

        // Notify the organizer's user account if we can resolve it
        if (event.getOrganizer() != null) {
            NotificationType type = approved
                    ? NotificationType.EVENT_APPROVED
                    : NotificationType.EVENT_REJECTED;
            String title = approved
                    ? "Your Event Has Been Published"
                    : "Your Event Publication Was Rejected";
            String reason = (request.reason() != null && !request.reason().isBlank())
                    ? " Reason: " + request.reason() : "";
            notificationService.send(
                    event.getOrganizer().getUserId(), type, title,
                    title + ": " + event.getTitle() + "." + reason, eventId);
        }
    }
}
