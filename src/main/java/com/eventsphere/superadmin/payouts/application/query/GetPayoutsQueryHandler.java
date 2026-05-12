package com.eventsphere.superadmin.payouts.application.query;

import com.eventsphere.domain.PayoutRepository;
import com.eventsphere.identity.dto.PayoutDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetPayoutsQueryHandler {

    private final PayoutRepository payoutRepository;

    public GetPayoutsQueryHandler(PayoutRepository payoutRepository) {
        this.payoutRepository = payoutRepository;
    }

    @Transactional(readOnly = true)
    public List<PayoutDto> handle() {
        return payoutRepository.findAll().stream().map(PayoutDto::from).toList();
    }
}
