package com.eventsphere.organizer.payouts.service;

import com.eventsphere.organizer.payouts.dto.OrganizerBankProfileResponse;
import com.eventsphere.organizer.payouts.dto.PayoutResponse;
import com.eventsphere.organizer.payouts.entity.OrganizerBankProfile;
import com.eventsphere.organizer.payouts.entity.Payout;
import com.eventsphere.organizer.payouts.entity.PayoutStatus;
import com.eventsphere.organizer.payouts.repository.OrganizerBankProfileRepository;
import com.eventsphere.organizer.payouts.repository.OrganizerPayoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PayoutQueryService {

    private final OrganizerPayoutRepository payoutRepository;
    private final OrganizerBankProfileRepository bankProfileRepository;

    public PayoutQueryService(OrganizerPayoutRepository payoutRepository, OrganizerBankProfileRepository bankProfileRepository) {
        this.payoutRepository = payoutRepository;
        this.bankProfileRepository = bankProfileRepository;
    }

    public OrganizerBankProfileResponse getBankProfileByTenantId(UUID tenantId) {
        return bankProfileRepository.findByTenantId(tenantId)
                .map(this::mapToBankProfileResponse)
                .orElse(null);
    }

    public List<PayoutResponse> getPayoutsByTenantId(UUID tenantId) {
        return payoutRepository.findByTenantId(tenantId).stream()
                .map(this::mapToPayoutResponse)
                .collect(Collectors.toList());
    }

    public List<PayoutResponse> getPayoutsByEventId(UUID eventId) {
        return payoutRepository.findByEventId(eventId).stream()
                .map(this::mapToPayoutResponse)
                .collect(Collectors.toList());
    }

    public List<PayoutResponse> getPendingPayouts() {
        return payoutRepository.findAll().stream() // Ideally should be a direct query for PENDING status
                .filter(p -> p.getStatus() == PayoutStatus.PENDING)
                .map(this::mapToPayoutResponse)
                .collect(Collectors.toList());
    }

    private OrganizerBankProfileResponse mapToBankProfileResponse(OrganizerBankProfile profile) {
        return new OrganizerBankProfileResponse(
                profile.getId(),
                profile.getTenantId(),
                profile.getAccountHolderName(),
                profile.getBankName(),
                profile.getAccountNumber(),
                profile.getRoutingNumber(),
                profile.getNegativeBalance()
        );
    }

    private PayoutResponse mapToPayoutResponse(Payout payout) {
        return new PayoutResponse(
                payout.getId(),
                payout.getEvent().getId(),
                payout.getTotalRevenue(),
                payout.getPlatformFee(),
                payout.getNetPayoutAmount(),
                payout.getStatus(),
                payout.getPaidAt(),
                payout.getCreatedAt()
        );
    }
}
