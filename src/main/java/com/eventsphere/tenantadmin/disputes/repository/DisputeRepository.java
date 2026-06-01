package com.eventsphere.tenantadmin.disputes.repository;

import com.eventsphere.tenantadmin.disputes.entity.DisputeStatus;
import com.eventsphere.tenantadmin.disputes.entity.Dispute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisputeRepository extends JpaRepository<Dispute, UUID> {

    List<Dispute> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<Dispute> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, DisputeStatus status);

    Optional<Dispute> findByIdAndTenantId(UUID id, UUID tenantId);
}
