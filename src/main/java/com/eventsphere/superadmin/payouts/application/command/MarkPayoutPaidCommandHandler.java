package com.eventsphere.superadmin.payouts.application.command;

import com.eventsphere.domain.Payout;
import com.eventsphere.domain.PayoutRepository;
import com.eventsphere.identity.dto.PayoutDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MarkPayoutPaidCommandHandler {

    private final PayoutRepository payoutRepository;

    public MarkPayoutPaidCommandHandler(PayoutRepository payoutRepository) {
        this.payoutRepository = payoutRepository;
    }

    @Transactional
    public PayoutDto handle(MarkPayoutPaidCommand command) {
        Payout payout = payoutRepository.findById(command.payoutId())
                .orElseThrow(() -> new IllegalArgumentException("Payout not found: " + command.payoutId()));

        if (payout.getStatus() == Payout.PayoutStatus.PAID) {
            throw new IllegalStateException("Payout " + command.payoutId() + " is already marked as paid.");
        }

        payout.setStatus(Payout.PayoutStatus.PAID);
        payout.setTransactionRef(command.transactionRef());
        return PayoutDto.from(payoutRepository.save(payout));
    }
}
