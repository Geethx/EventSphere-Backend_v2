package com.eventsphere.domain.controller;

import com.eventsphere.domain.dto.*;
import com.eventsphere.domain.service.TenantAdminService;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenant-admin")
public class TenantAdminController {

    private final TenantAdminService tenantAdminService;
    private final UserRepository userRepository;

    public TenantAdminController(TenantAdminService tenantAdminService, UserRepository userRepository) {
        this.tenantAdminService = tenantAdminService;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findById(UUID.fromString(subject)).orElseThrow();
    }

    private UUID getCurrentTenantId() {
        return getCurrentUser().getTenant().getId();
    }

    @GetMapping("/dashboard/stats")
    public DashboardStatsDto getDashboardStats() {
        return tenantAdminService.getDashboardStats(getCurrentTenantId());
    }

    @GetMapping("/approvals/organizers")
    public List<OrganizerRequestDto> getPendingOrganizers() {
        return tenantAdminService.getPendingOrganizers(getCurrentTenantId());
    }

    @PostMapping("/approvals/organizers/{id}/approve")
    public ResponseEntity<Void> approveOrganizer(@PathVariable UUID id) {
        tenantAdminService.approveOrganizer(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/approvals/organizers/{id}/reject")
    public ResponseEntity<Void> rejectOrganizer(@PathVariable UUID id) {
        tenantAdminService.rejectOrganizer(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/approvals/events")
    public List<EventDto> getPendingEvents() {
        return tenantAdminService.getPendingEvents(getCurrentTenantId());
    }

    @PostMapping("/approvals/events/{id}/approve")
    public ResponseEntity<Void> approveEvent(@PathVariable UUID id) {
        tenantAdminService.approveEvent(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/approvals/events/{id}/reject")
    public ResponseEntity<Void> rejectEvent(@PathVariable UUID id) {
        tenantAdminService.rejectEvent(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/disputes")
    public List<DisputeDto> getDisputes() {
        return tenantAdminService.getDisputes(getCurrentTenantId());
    }

    @PutMapping("/disputes/{id}/status")
    public ResponseEntity<Void> updateDisputeStatus(@PathVariable UUID id, @RequestBody java.util.Map<String, String> payload) {
        tenantAdminService.updateDisputeStatus(id, payload.get("status"));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/disputes/{id}/warn")
    public ResponseEntity<Void> warnOrganizer(@PathVariable UUID id) {
        tenantAdminService.warnOrganizer(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/disputes/{id}/suspend")
    public ResponseEntity<Void> suspendOrganizer(@PathVariable UUID id) {
        tenantAdminService.suspendOrganizer(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/settings")
    public TenantSettingsDto getTenantSettings() {
        User u = getCurrentUser();
        return tenantAdminService.getTenantSettings(u.getTenant().getId(), u);
    }

    @PutMapping("/settings")
    public ResponseEntity<Void> updateTenantSettings(@RequestBody TenantSettingsDto req) {
        tenantAdminService.updateTenantSettings(getCurrentTenantId(), req);
        return ResponseEntity.ok().build();
    }
}
