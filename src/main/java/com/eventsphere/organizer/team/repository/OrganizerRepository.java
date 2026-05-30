package com.eventsphere.organizer.team.repository;

import com.eventsphere.organizer.team.entity.Organizer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface OrganizerRepository extends JpaRepository<Organizer, UUID> {
    Optional<Organizer> findByUserId(UUID userId);
    Optional<Organizer> findByUserIdAndTenantId(UUID userId, UUID tenantId);
    java.util.List<Organizer> findAllByTenantId(UUID tenantId);
    java.util.List<Organizer> findTop5ByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
