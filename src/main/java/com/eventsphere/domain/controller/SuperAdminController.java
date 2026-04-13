package com.eventsphere.domain.controller;

import com.eventsphere.domain.Announcement;
import com.eventsphere.domain.Tenant;
import com.eventsphere.domain.service.SuperAdminService;
import com.eventsphere.identity.dto.*;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for Super Admin operations.
 * All endpoints require an authenticated Supabase JWT (enforced by SecurityConfig).
 * Role-based access is enforced at the frontend routing level; the backend simply
 * requires authentication to prevent unauthenticated access.
 */
@RestController
@RequestMapping("/api/admin")
public class SuperAdminController {

    private final SuperAdminService superAdminService;

    public SuperAdminController(SuperAdminService superAdminService) {
        this.superAdminService = superAdminService;
    }

    /** Seed demo payouts if the table is empty (dev convenience). */
    @PostConstruct
    void seedDemoData() {
        superAdminService.seedPayoutsIfEmpty();
    }

    // ─── Tenants ─────────────────────────────────────────────────────────────

    @GetMapping("/tenants")
    public List<Tenant> listAllTenants() {
        return superAdminService.listAllTenants();
    }

    @PostMapping("/tenants")
    @ResponseStatus(HttpStatus.CREATED)
    public Tenant onboardTenant(@Valid @RequestBody OnboardTenantRequest body) {
        return superAdminService.onboardTenant(body);
    }

    // ─── Payouts ─────────────────────────────────────────────────────────────

    @GetMapping("/payouts")
    public List<PayoutDto> listPayouts() {
        return superAdminService.listPayouts();
    }

    @PostMapping("/payouts/{id}/mark-paid")
    public PayoutDto markPaid(@PathVariable UUID id, @Valid @RequestBody MarkPaidRequest body) {
        return superAdminService.markPaid(id, body);
    }

    // ─── Announcements ───────────────────────────────────────────────────────

    @GetMapping("/announcements")
    public List<Announcement> listAnnouncements() {
        return superAdminService.listAnnouncements();
    }

    @PostMapping("/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    public Announcement createAnnouncement(@Valid @RequestBody AnnouncementRequest body) {
        return superAdminService.createAnnouncement(body);
    }

    // ─── Email Campaigns ─────────────────────────────────────────────────────

    @PostMapping("/emails/campaign")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void sendEmailCampaign(@Valid @RequestBody EmailCampaignRequest body) {
        superAdminService.sendEmailCampaign(body);
    }
}
