package com.eventsphere.identity.repository;

import com.eventsphere.identity.entity.OrganizerApprovalStatus;
import com.eventsphere.identity.entity.OrganizerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, UUID> {

    Optional<OrganizerProfile> findByUserId(UUID userId);

    /** List pending organizer registrations within a specific tenant. */
    @Query("""
        SELECT op FROM OrganizerProfile op
        JOIN FETCH op.user u
        WHERE op.approvalStatus = :status
          AND u.tenant.id = :tenantId
        """)
    List<OrganizerProfile> findByApprovalStatusAndTenantId(
            @Param("status")   OrganizerApprovalStatus status,
            @Param("tenantId") UUID tenantId);
}
