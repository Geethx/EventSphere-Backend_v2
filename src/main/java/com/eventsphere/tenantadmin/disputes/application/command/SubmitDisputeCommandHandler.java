package com.eventsphere.tenantadmin.disputes.application.command;

import com.eventsphere.tenantadmin.disputes.dto.SubmitDisputeRequest;
import com.eventsphere.tenantadmin.disputes.entity.Dispute;
import com.eventsphere.tenantadmin.disputes.repository.DisputeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SubmitDisputeCommandHandler {

    private final DisputeRepository disputeRepository;

    public SubmitDisputeCommandHandler(DisputeRepository disputeRepository) {
        this.disputeRepository = disputeRepository;
    }

    @Transactional
    public UUID handle(SubmitDisputeRequest request) {
        Dispute dispute = new Dispute();
        dispute.setTargetId(request.targetId());
        dispute.setTargetType(request.targetType());
        dispute.setTenantId(request.tenantId());
        // If reporterId is null, we can generate a random UUID to signify an anonymous reporter.
        dispute.setReporterId(request.reporterId() != null ? request.reporterId() : UUID.randomUUID());
        dispute.setReason(request.reason());
        dispute.setDescription(request.description());

        Dispute saved = disputeRepository.save(dispute);
        return saved.getId();
    }
}
