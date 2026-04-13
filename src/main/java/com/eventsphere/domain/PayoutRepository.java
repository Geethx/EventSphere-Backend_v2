package com.eventsphere.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PayoutRepository extends JpaRepository<Payout, UUID> {
}
