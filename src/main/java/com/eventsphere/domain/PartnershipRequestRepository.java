package com.eventsphere.domain;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnershipRequestRepository extends JpaRepository<PartnershipRequest, UUID> {}
