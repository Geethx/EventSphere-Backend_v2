package com.eventsphere.tenantadmin.disputes.application.command;

import com.eventsphere.tenantadmin.disputes.dto.UpdateDisputeStatusRequest;
import com.eventsphere.tenantadmin.disputes.entity.Dispute;
import com.eventsphere.tenantadmin.disputes.repository.DisputeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Command: Updates the status of a dispute.
 */
@Service
public class UpdateDisputeStatusCommandHandler {

    private final DisputeRepository disputeRepository;

    public UpdateDisputeStatusCommandHandler(DisputeRepository disputeRepository) {
        this.disputeRepository = disputeRepository;
    }

    @Transactional
    public void handle(UUID disputeId, UUID tenantId, UpdateDisputeStatusRequest request) {
        Dispute dispute = disputeRepository.findByIdAndTenantId(disputeId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Dispute not found or does not belong to your tenant"));

        dispute.setStatus(request.status());
        disputeRepository.save(dispute);
    }
}
