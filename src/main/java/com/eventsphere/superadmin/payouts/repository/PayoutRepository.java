package com.eventsphere.superadmin.payouts.repository;

import com.eventsphere.superadmin.payouts.entity.Payout;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PayoutRepository extends JpaRepository<Payout, UUID> {
}
