package com.eventsphere.superadmin.onboarding.web;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.publicapi.contact.entity.PartnershipRequest;
import com.eventsphere.publicapi.contact.repository.PartnershipRequestRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequestMapping("/api/v1/superadmin/partnerships")
public class SuperAdminPartnershipController {

    private final PartnershipRequestRepository partnershipRequestRepository;

    public SuperAdminPartnershipController(PartnershipRequestRepository partnershipRequestRepository) {
        this.partnershipRequestRepository = partnershipRequestRepository;
    }

    /**
     * GET /api/v1/superadmin/partnerships
     * Returns all partnership requests for the Super Admin dashboard.
     */
    @GetMapping
    public ResponseEntity<List<PartnershipRequest>> getAllPartnershipRequests() {
        return ResponseEntity.ok(partnershipRequestRepository.findAllByOrderByCreatedAtDesc());
    }
}
