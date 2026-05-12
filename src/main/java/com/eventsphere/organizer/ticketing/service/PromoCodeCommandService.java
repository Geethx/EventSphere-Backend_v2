package com.eventsphere.organizer.ticketing.service;

import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.ticketing.dto.CreatePromoCodeRequest;
import com.eventsphere.organizer.ticketing.dto.PromoCodeResponse;
import com.eventsphere.organizer.ticketing.dto.ValidatePromoCodeRequest;
import com.eventsphere.organizer.ticketing.dto.ValidatePromoCodeResponse;
import com.eventsphere.organizer.ticketing.entity.PromoCode;
import com.eventsphere.organizer.ticketing.repository.PromoCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Write operations for promo codes.
 * Note: {@code validate} is a query-side read but increments {@code usesCount}
 * only when a booking is confirmed (see {@link BookingCommandService}).
 */
@Service
@Transactional
public class PromoCodeCommandService {

    private final PromoCodeRepository promoCodeRepository;
    private final EventRepository eventRepository;

    public PromoCodeCommandService(PromoCodeRepository promoCodeRepository,
                                   EventRepository eventRepository) {
        this.promoCodeRepository = promoCodeRepository;
        this.eventRepository = eventRepository;
    }

    public PromoCodeResponse createPromoCode(UUID eventId, CreatePromoCodeRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        if (promoCodeRepository.existsByCode(request.code())) {
            throw new IllegalArgumentException("Promo code already exists: " + request.code());
        }

        PromoCode promo = new PromoCode();
        promo.setEvent(event);
        promo.setCode(request.code().toUpperCase());
        promo.setDiscountType(request.discountType());
        promo.setDiscountValue(request.discountValue());
        promo.setValidUntil(request.validUntil());
        promo.setMaxUses(request.maxUses());
        promo.setUsesCount(0);

        return PromoCodeResponse.from(promoCodeRepository.save(promo));
    }

    public void deactivatePromoCode(UUID promoCodeId) {
        PromoCode promo = promoCodeRepository.findById(promoCodeId)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found: " + promoCodeId));
        promoCodeRepository.delete(promo); // soft-delete via @SQLDelete
    }

    /**
     * Validates a promo code and calculates the discounted amount.
     * Does NOT increment usesCount — that happens in createBooking.
     */
    @Transactional(readOnly = true)
    public ValidatePromoCodeResponse validateCode(ValidatePromoCodeRequest request) {
        PromoCode promo = promoCodeRepository.findByCode(request.code().toUpperCase())
                .orElse(null);

        if (promo == null) {
            return invalid(null, request.code(), request.originalAmount(), "Promo code not found");
        }

        // Check event match
        if (!promo.getEvent().getId().equals(request.eventId())) {
            return invalid(promo.getId(), request.code(), request.originalAmount(),
                    "This promo code is not valid for this event");
        }

        // Check expiry
        if (promo.getValidUntil() != null && promo.getValidUntil().isBefore(LocalDateTime.now())) {
            return invalid(promo.getId(), request.code(), request.originalAmount(), "Promo code has expired");
        }

        // Check usage limit
        if (promo.getMaxUses() != null && promo.getUsesCount() >= promo.getMaxUses()) {
            return invalid(promo.getId(), request.code(), request.originalAmount(), "Promo code usage limit reached");
        }

        BigDecimal discounted = calculateDiscounted(request.originalAmount(), promo);

        return new ValidatePromoCodeResponse(
                promo.getId(),
                promo.getCode(),
                promo.getDiscountType(),
                promo.getDiscountValue(),
                request.originalAmount(),
                discounted,
                true,
                "Promo code is valid"
        );
    }

    /**
     * Increments usesCount — called internally by BookingCommandService upon booking confirmation.
     */
    public void incrementUsage(UUID promoCodeId) {
        PromoCode promo = promoCodeRepository.findById(promoCodeId)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found: " + promoCodeId));
        promo.setUsesCount(promo.getUsesCount() + 1);
        promoCodeRepository.save(promo);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    public static BigDecimal calculateDiscounted(BigDecimal original, PromoCode promo) {
        if ("PERCENTAGE".equals(promo.getDiscountType())) {
            BigDecimal discount = original.multiply(promo.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal result = original.subtract(discount);
            return result.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : result;
        } else { // FLAT
            BigDecimal result = original.subtract(promo.getDiscountValue());
            return result.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : result;
        }
    }

    private static ValidatePromoCodeResponse invalid(UUID id, String code,
                                                      BigDecimal original, String message) {
        return new ValidatePromoCodeResponse(id, code, null, null, original, original,
                false, message);
    }
}
