package com.eventsphere.superadmin.payouts.application.query;

import com.eventsphere.superadmin.payouts.repository.PayoutRepository;
import com.eventsphere.superadmin.payouts.web.PayoutDto;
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
