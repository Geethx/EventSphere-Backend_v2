package com.eventsphere.tenantadmin.approvals.application.command;

import com.eventsphere.identity.entity.OrganizerApprovalStatus;
import com.eventsphere.identity.entity.OrganizerProfile;
import com.eventsphere.identity.entity.UserStatus;
import com.eventsphere.identity.repository.OrganizerProfileRepository;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.notifications.event.OrganizerApprovedEvent;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.tenantadmin.approvals.dto.ApprovalDecisionRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Command: Approves or rejects an organizer registration request.
 * <ul>
 *   <li>APPROVED → sets OrganizerProfile.approvalStatus = APPROVED and User.status = ACTIVE</li>
 *   <li>REJECTED  → sets OrganizerProfile.approvalStatus = REJECTED; user remains PENDING</li>
 * </ul>
 */
@Service
public class ApproveRejectOrganizerCommandHandler {

    private final OrganizerProfileRepository organizerProfileRepository;
    private final UserRepository userRepository;
    private final OrganizerRepository organizerRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ApproveRejectOrganizerCommandHandler(
            OrganizerProfileRepository organizerProfileRepository,
            UserRepository userRepository,
            OrganizerRepository organizerRepository,
            ApplicationEventPublisher eventPublisher) {
        this.organizerProfileRepository = organizerProfileRepository;
        this.userRepository = userRepository;
        this.organizerRepository = organizerRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void handle(UUID requestId, UUID tenantId, ApprovalDecisionRequest request) {
        OrganizerProfile profile = organizerProfileRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer registration request not found"));

        // Ensure the request belongs to this tenant
        if (profile.getUser().getTenant() == null
                || !tenantId.equals(profile.getUser().getTenant().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This request does not belong to your tenant");
        }

        boolean approved = "APPROVED".equalsIgnoreCase(request.decision());

        profile.setApprovalStatus(approved
                ? OrganizerApprovalStatus.APPROVED
                : OrganizerApprovalStatus.REJECTED);

        profile.getUser().setStatus(approved ? UserStatus.ACTIVE : UserStatus.REJECTED);
        userRepository.save(profile.getUser());

        if (approved) {
            if (organizerRepository.findByUserId(profile.getUser().getId()).isEmpty()) {
                Organizer newOrganizer = new Organizer(
                        profile.getUser().getId(),
                        tenantId,
                        profile.getClubName(),
                        profile.getUser().getEmail()
                );
                organizerRepository.save(newOrganizer);
            }
        }

        organizerProfileRepository.save(profile);

        // Publish event for in-app notification
        OrganizerApprovedEvent event = new OrganizerApprovedEvent(
                profile.getUser().getId(),
                approved,
                request.reason()
        );
        eventPublisher.publishEvent(event);
    }
}
