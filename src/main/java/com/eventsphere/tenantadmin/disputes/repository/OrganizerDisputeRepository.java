package com.eventsphere.tenantadmin.disputes.repository;

import com.eventsphere.tenantadmin.disputes.entity.DisputeStatus;
import com.eventsphere.tenantadmin.disputes.entity.OrganizerDispute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizerDisputeRepository extends JpaRepository<OrganizerDispute, UUID> {

    List<OrganizerDispute> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<OrganizerDispute> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, DisputeStatus status);

    Optional<OrganizerDispute> findByIdAndTenantId(UUID id, UUID tenantId);
}
