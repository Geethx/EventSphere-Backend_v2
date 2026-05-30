package com.eventsphere.publicapi.contact.repository;

import com.eventsphere.publicapi.contact.entity.PartnershipRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PartnershipRequestRepository extends JpaRepository<PartnershipRequest, UUID> {
    List<PartnershipRequest> findAllByOrderByCreatedAtDesc();
}
