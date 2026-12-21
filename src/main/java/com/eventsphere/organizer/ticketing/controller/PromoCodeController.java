package com.eventsphere.organizer.ticketing.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.organizer.ticketing.dto.CreatePromoCodeRequest;
import com.eventsphere.organizer.ticketing.dto.PromoCodeResponse;
import com.eventsphere.organizer.ticketing.dto.ValidatePromoCodeRequest;
import com.eventsphere.organizer.ticketing.dto.ValidatePromoCodeResponse;
import com.eventsphere.organizer.ticketing.service.PromoCodeCommandService;
import com.eventsphere.organizer.ticketing.service.PromoCodeQueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for promo code management.
 * The public validate endpoint is accessible without authentication.
 */
@RestController
public class PromoCodeController {

    private final PromoCodeCommandService commandService;
    private final PromoCodeQueryService queryService;

    public PromoCodeController(PromoCodeCommandService commandService,
                               PromoCodeQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    // ─── Organizer-scoped endpoints ───────────────────────────────────────────

    @GetMapping("/api/v1/organizers/events/{eventId}/promo-codes")
    @PreAuthorize("@authz.ownsEvent(#eventId)")
    public ResponseEntity<List<PromoCodeResponse>> listPromoCodes(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(queryService.listByEvent(eventId));
    }

    @PostMapping("/api/v1/organizers/events/{eventId}/promo-codes")
    @PreAuthorize("@authz.ownsEvent(#eventId)")
    public ResponseEntity<PromoCodeResponse> createPromoCode(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreatePromoCodeRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        PromoCodeResponse response = commandService.createPromoCode(eventId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/api/v1/organizers/promo-codes/{promoCodeId}")
    @PreAuthorize("@authz.ownsPromoCode(#promoCodeId)")
    public ResponseEntity<Void> deactivatePromoCode(
            @PathVariable UUID promoCodeId,
            @AuthenticationPrincipal Jwt jwt) {
        commandService.deactivatePromoCode(promoCodeId);
        return ResponseEntity.noContent().build();
    }

    // ─── Public endpoint (no auth) ────────────────────────────────────────────

    /**
     * Validates a promo code and returns the calculated discounted price.
     * Does NOT increment usesCount — that happens only upon booking confirmation.
     */
    @PostMapping("/api/public/promo-codes/validate")
    public ResponseEntity<ValidatePromoCodeResponse> validatePromoCode(
            @RequestBody @Valid ValidatePromoCodeRequest request) {
        return ResponseEntity.ok(commandService.validateCode(request));
    }
}
