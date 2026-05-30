package com.eventsphere.organizer.ticketing.service;

import com.eventsphere.organizer.ticketing.dto.PromoCodeResponse;
import com.eventsphere.organizer.ticketing.repository.PromoCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for promo codes (CQRS query side).
 */
@Service
@Transactional(readOnly = true)
public class PromoCodeQueryService {

    private final PromoCodeRepository promoCodeRepository;

    public PromoCodeQueryService(PromoCodeRepository promoCodeRepository) {
        this.promoCodeRepository = promoCodeRepository;
    }

    public List<PromoCodeResponse> listByEvent(UUID eventId) {
        return promoCodeRepository.findByEventId(eventId)
                .stream()
                .map(PromoCodeResponse::from)
                .toList();
    }

    public PromoCodeResponse getById(UUID id) {
        return promoCodeRepository.findById(id)
                .map(PromoCodeResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found: " + id));
    }
}
