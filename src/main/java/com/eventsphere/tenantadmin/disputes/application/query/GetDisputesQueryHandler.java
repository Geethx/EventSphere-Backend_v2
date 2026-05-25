package com.eventsphere.tenantadmin.disputes.application.query;

import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.tenantadmin.disputes.dto.DisputeDto;
import com.eventsphere.tenantadmin.disputes.entity.OrganizerDispute;
import com.eventsphere.tenantadmin.disputes.repository.OrganizerDisputeRepository;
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

    private final OrganizerDisputeRepository disputeRepository;
    private final OrganizerRepository organizerRepository;

    public GetDisputesQueryHandler(OrganizerDisputeRepository disputeRepository,
                                   OrganizerRepository organizerRepository) {
        this.disputeRepository = disputeRepository;
        this.organizerRepository = organizerRepository;
    }

    @Transactional(readOnly = true)
    public List<DisputeDto> handle(UUID tenantId) {
        return disputeRepository
                .findByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(d -> toDto(d))
                .toList();
    }

    private DisputeDto toDto(OrganizerDispute d) {
        Optional<Organizer> org = organizerRepository.findById(d.getOrganizerId());
        String orgName = org.map(Organizer::getOrganizationName).orElse("Unknown");
        return new DisputeDto(
                d.getId(),
                d.getOrganizerId(),
                orgName,
                d.getReporterId(),
                d.getSubject(),
                d.getDescription(),
                d.getStatus(),
                d.getCreatedAt(),
                d.getUpdatedAt()
        );
    }
}
