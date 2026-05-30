package com.eventsphere.organizer.team.repository;

import com.eventsphere.organizer.team.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {
    List<TeamMember> findByOrganizerId(UUID organizerId);
    Optional<TeamMember> findByOrganizerIdAndUserId(UUID organizerId, UUID userId);
}
