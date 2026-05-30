package com.eventsphere.publicapi.home.controller;

import com.eventsphere.publicapi.home.dto.PlatformStatsResponse;
import com.eventsphere.publicapi.home.dto.TenantSummaryResponse;
import com.eventsphere.publicapi.home.service.HomeQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public endpoints for the landing/home page — no authentication required.
 */
@RestController
@RequestMapping("/api/public/home")
public class HomeController {

    private final HomeQueryService homeQueryService;

    public HomeController(HomeQueryService homeQueryService) {
        this.homeQueryService = homeQueryService;
    }

    /**
     * GET /api/public/home/stats
     * Returns aggregate platform metrics: total universities, events hosted, tickets sold.
     */
    @GetMapping("/stats")
    public ResponseEntity<PlatformStatsResponse> getPlatformStats() {
        return ResponseEntity.ok(homeQueryService.getPlatformStats());
    }

    /**
     * GET /api/public/home/universities
     * Returns a list of active universities (tenants) for the public listing.
     */
    @GetMapping("/universities")
    public ResponseEntity<List<TenantSummaryResponse>> getActiveUniversities() {
        return ResponseEntity.ok(homeQueryService.getActiveTenants());
    }

    /**
     * GET /api/public/home/universities/{slug}
     * Returns the details of a specific active university (tenant).
     */
    @GetMapping("/universities/{slug}")
    public ResponseEntity<TenantSummaryResponse> getUniversityBySlug(@org.springframework.web.bind.annotation.PathVariable String slug) {
        return ResponseEntity.ok(homeQueryService.getTenantBySlug(slug));
    }
}
