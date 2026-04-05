package com.eventsphere.domain.service;

import com.eventsphere.domain.PartnershipRequest;
import com.eventsphere.domain.PartnershipRequestRepository;
import com.eventsphere.identity.dto.PartnershipRequestDto;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartnershipRequestService {

    private final PartnershipRequestRepository partnershipRequestRepository;

    public PartnershipRequestService(PartnershipRequestRepository partnershipRequestRepository) {
        this.partnershipRequestRepository = partnershipRequestRepository;
    }

    @Transactional
    public void submit(PartnershipRequestDto dto) {
        PartnershipRequest entity = new PartnershipRequest();
        entity.setUniversityName(dto.universityName().trim());
        entity.setRepresentativeName(dto.representativeName().trim());
        entity.setDesignation(dto.designation().trim());
        entity.setOfficialEmail(dto.officialEmail().trim().toLowerCase(Locale.ROOT));
        entity.setPhone(dto.phone().trim());
        entity.setMessage(dto.message() != null ? dto.message().trim() : null);
        partnershipRequestRepository.save(entity);
    }
}
