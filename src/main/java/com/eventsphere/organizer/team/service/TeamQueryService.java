package com.eventsphere.organizer.team.service;

import com.eventsphere.organizer.team.dto.TeamMemberResponse;
import com.eventsphere.organizer.team.entity.TeamMember;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.entity.TeamMemberRole;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.organizer.team.repository.TeamMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for the team management feature.
 * Separated from {@link TeamCommandService} following CQRS principles.
 */
@Service
@Transactional(readOnly = true)
public class TeamQueryService {

    private final TeamMemberRepository teamMemberRepository;
    private final OrganizerRepository organizerRepository;

    public TeamQueryService(TeamMemberRepository teamMemberRepository, OrganizerRepository organizerRepository) {
        this.teamMemberRepository = teamMemberRepository;
        this.organizerRepository = organizerRepository;
    }

    /**
     * Lists all active team members for an organizer.
     * Verifies the requesting user is a member of the organization.
     */
    public List<TeamMemberResponse> listMembers(UUID organizerId, UUID requestingUserId) {
        // Authorization: requesting user must be part of this org or the owner
        Organizer organizer = organizerRepository.findByUserId(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));
        
        verifyAccess(organizer, requestingUserId);

        return teamMemberRepository.findByOrganizerId(organizer.getId())
                .stream()
                .map(TeamMemberResponse::from)
                .toList();
    }

    /**
     * Retrieves a single team member by ID.
     * Verifies both the requesting user and the target belong to the same organization.
     */
    public TeamMemberResponse getMember(UUID organizerId, UUID memberId, UUID requestingUserId) {
        Organizer organizer = organizerRepository.findByUserId(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));

        // Authorization check
        verifyAccess(organizer, requestingUserId);

        TeamMember target = teamMemberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Team member not found: " + memberId));

        if (!target.getOrganizer().getId().equals(organizer.getId())) {
            throw new IllegalArgumentException("Member does not belong to this organization");
        }

        return TeamMemberResponse.from(target);
    }

    private void verifyAccess(Organizer organizer, UUID requestingUserId) {
        if (organizer.getUserId().equals(requestingUserId)) {
            return; // Owner has access
        }
        
        teamMemberRepository.findByOrganizerIdAndUserId(organizer.getId(), requestingUserId)
                .orElseThrow(() -> new SecurityException("You are not a member of this organization"));
    }
}
