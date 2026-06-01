package com.eventsphere.organizer.team.service;

import com.eventsphere.organizer.team.dto.InviteMemberRequest;
import com.eventsphere.organizer.team.dto.TeamMemberResponse;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.entity.TeamMember;
import com.eventsphere.organizer.team.entity.TeamMemberRole;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.organizer.team.repository.TeamMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class TeamCommandService {

    private final TeamMemberRepository teamMemberRepository;
    private final OrganizerRepository organizerRepository;

    public TeamCommandService(TeamMemberRepository teamMemberRepository,
                              OrganizerRepository organizerRepository) {
        this.teamMemberRepository = teamMemberRepository;
        this.organizerRepository = organizerRepository;
    }

    public TeamMemberResponse inviteMember(UUID organizerId, UUID currentUserId,
                                           InviteMemberRequest request) {
        Organizer organizer = organizerRepository.findByUserId(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found: " + organizerId));

        TeamMemberRole currentUserRole = getCurrentUserRole(organizer, currentUserId);
        TeamMember currentUser = getCurrentUser(organizer, currentUserId);

        if (currentUserRole == TeamMemberRole.GATE_SCANNER) {
            throw new SecurityException("Gate scanners cannot invite members");
        }

        // Prevent non-organizers from granting ORGANIZER role
        if (request.role() == TeamMemberRole.ORGANIZER
                && currentUserRole != TeamMemberRole.ORGANIZER) {
            throw new SecurityException("Only the main ORGANIZER can grant ORGANIZER role");
        }

        TeamMember newMember = new TeamMember(organizer, request.newUserId(), request.role(), currentUser);
        return TeamMemberResponse.from(teamMemberRepository.save(newMember));
    }

    public void removeMember(UUID organizerId, UUID currentUserId, UUID targetMemberId) {
        Organizer organizer = organizerRepository.findByUserId(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found: " + organizerId));
        TeamMemberRole currentUserRole = getCurrentUserRole(organizer, currentUserId);

        TeamMember targetMember = teamMemberRepository.findById(targetMemberId)
                .orElseThrow(() -> new IllegalArgumentException("Target member not found: " + targetMemberId));

        if (!targetMember.getOrganizer().getId().equals(organizer.getId())) {
            throw new IllegalArgumentException("Target member does not belong to this organization");
        }

        // Business rule: the main ORGANIZER record cannot be deleted
        if (targetMember.getRole() == TeamMemberRole.ORGANIZER) {
            throw new SecurityException("Cannot remove the main ORGANIZER from the team");
        }

        if (currentUserRole == TeamMemberRole.GATE_SCANNER) {
            throw new SecurityException("Gate scanners cannot remove members");
        }

        teamMemberRepository.delete(targetMember);
    }

    /**
     * Updates the role of a team member.
     * Business rules:
     * <ul>
     *   <li>The main ORGANIZER's role cannot be changed by anyone.</li>
     *   <li>A CO_ORGANIZER cannot assign or revoke the ORGANIZER role.</li>
     *   <li>A GATE_SCANNER has no permission to change roles.</li>
     * </ul>
     */
    public TeamMemberResponse updateMemberRole(UUID organizerId, UUID currentUserId,
                                               UUID targetMemberId, TeamMemberRole newRole) {
        Organizer organizer = organizerRepository.findByUserId(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found: " + organizerId));
        TeamMemberRole currentUserRole = getCurrentUserRole(organizer, currentUserId);

        TeamMember targetMember = teamMemberRepository.findById(targetMemberId)
                .orElseThrow(() -> new IllegalArgumentException("Target member not found: " + targetMemberId));

        if (!targetMember.getOrganizer().getId().equals(organizer.getId())) {
            throw new IllegalArgumentException("Target member does not belong to this organization");
        }

        // Rule 1: Cannot change the main ORGANIZER's role
        if (targetMember.getRole() == TeamMemberRole.ORGANIZER) {
            throw new SecurityException("The main ORGANIZER's role cannot be modified");
        }

        // Rule 2: GATE_SCANNER has no permission to change roles
        if (currentUserRole == TeamMemberRole.GATE_SCANNER) {
            throw new SecurityException("Gate scanners cannot change member roles");
        }

        // Rule 3: CO_ORGANIZER cannot grant or assign ORGANIZER role
        if (currentUserRole == TeamMemberRole.CO_ORGANIZER
                && newRole == TeamMemberRole.ORGANIZER) {
            throw new SecurityException("CO_ORGANIZERs cannot assign the ORGANIZER role");
        }

        targetMember.setRole(newRole);
        return TeamMemberResponse.from(teamMemberRepository.save(targetMember));
    }

    private TeamMemberRole getCurrentUserRole(Organizer organizer, UUID currentUserId) {
        if (organizer.getUserId().equals(currentUserId)) {
            return TeamMemberRole.ORGANIZER;
        }
        return teamMemberRepository.findByOrganizerIdAndUserId(organizer.getId(), currentUserId)
                .map(TeamMember::getRole)
                .orElseThrow(() -> new SecurityException("You are not a member of this organization"));
    }

    private TeamMember getCurrentUser(Organizer organizer, UUID currentUserId) {
        if (organizer.getUserId().equals(currentUserId)) {
            return null; // Owner doesn't have a TeamMember entity by default
        }
        return teamMemberRepository.findByOrganizerIdAndUserId(organizer.getId(), currentUserId)
                .orElseThrow(() -> new SecurityException("You are not a member of this organization"));
    }
}
