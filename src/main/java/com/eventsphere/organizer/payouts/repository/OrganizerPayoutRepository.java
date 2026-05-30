package com.eventsphere.organizer.payouts.repository;

import com.eventsphere.organizer.payouts.entity.Payout;
import com.eventsphere.organizer.payouts.entity.PayoutStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizerPayoutRepository extends JpaRepository<Payout, UUID> {
    List<Payout> findByEventId(UUID eventId);
    List<Payout> findByTenantId(UUID tenantId);
    Optional<Payout> findByEventIdAndStatus(UUID eventId, PayoutStatus status);
}
