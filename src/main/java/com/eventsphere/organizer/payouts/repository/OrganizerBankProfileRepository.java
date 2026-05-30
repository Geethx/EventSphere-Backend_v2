package com.eventsphere.organizer.payouts.repository;

import com.eventsphere.organizer.payouts.entity.OrganizerBankProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganizerBankProfileRepository extends JpaRepository<OrganizerBankProfile, UUID> {
    Optional<OrganizerBankProfile> findByTenantId(UUID tenantId);
}
