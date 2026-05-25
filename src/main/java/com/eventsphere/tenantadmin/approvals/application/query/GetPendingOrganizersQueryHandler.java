package com.eventsphere.tenantadmin.approvals.application.query;

import com.eventsphere.identity.entity.OrganizerApprovalStatus;
import com.eventsphere.identity.entity.OrganizerProfile;
import com.eventsphere.identity.repository.OrganizerProfileRepository;
import com.eventsphere.tenantadmin.approvals.dto.PendingOrganizerDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * CQRS Query: Lists organizer registrations pending approval for a tenant.
 */
@Service
public class GetPendingOrganizersQueryHandler {

    private final OrganizerProfileRepository organizerProfileRepository;

    public GetPendingOrganizersQueryHandler(OrganizerProfileRepository organizerProfileRepository) {
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional(readOnly = true)
    public List<PendingOrganizerDto> handle(UUID tenantId) {
        return organizerProfileRepository
                .findByApprovalStatusAndTenantId(OrganizerApprovalStatus.PENDING, tenantId)
                .stream()
                .map(op -> new PendingOrganizerDto(
                        op.getId(),
                        op.getUser().getId(),
                        op.getUser().getFullName(),
                        op.getUser().getEmail(),
                        op.getClubName(),
                        op.getApprovalDocumentUrl(),
                        null   // OrganizerProfile has no createdAt; extend if needed
                ))
                .toList();
    }
}
