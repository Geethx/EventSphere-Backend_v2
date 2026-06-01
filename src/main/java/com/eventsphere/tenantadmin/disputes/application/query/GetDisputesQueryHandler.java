package com.eventsphere.tenantadmin.disputes.application.query;

import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.tenantadmin.disputes.dto.DisputeDto;
import com.eventsphere.tenantadmin.disputes.entity.Dispute;
import com.eventsphere.tenantadmin.disputes.entity.TargetType;
import com.eventsphere.tenantadmin.disputes.repository.DisputeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * CQRS Query: Returns all disputes for a tenant, newest first.
 */
@Service
public class GetDisputesQueryHandler {

    private final DisputeRepository disputeRepository;
    private final OrganizerRepository organizerRepository;
    private final EventRepository eventRepository;

    public GetDisputesQueryHandler(DisputeRepository disputeRepository,
                                   OrganizerRepository organizerRepository,
                                   EventRepository eventRepository) {
        this.disputeRepository = disputeRepository;
        this.organizerRepository = organizerRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<DisputeDto> handle(UUID tenantId) {
        return disputeRepository
                .findByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(d -> toDto(d))
                .toList();
    }

    private DisputeDto toDto(Dispute d) {
        String targetName = "Unknown";
        if (d.getTargetType() == TargetType.ORGANIZER) {
            targetName = organizerRepository.findById(d.getTargetId())
                    .map(Organizer::getOrganizationName).orElse("Unknown Organizer");
        } else if (d.getTargetType() == TargetType.EVENT) {
            targetName = eventRepository.findById(d.getTargetId())
                    .map(com.eventsphere.organizer.events.entity.Event::getTitle).orElse("Unknown Event");
        }

        return new DisputeDto(
                d.getId(),
                d.getTargetId(),
                targetName,
                d.getTargetType(),
                d.getReporterId(),
                d.getReason(),
                d.getDescription(),
                d.getStatus(),
                d.getCreatedAt(),
                d.getUpdatedAt()
        );
    }
}
