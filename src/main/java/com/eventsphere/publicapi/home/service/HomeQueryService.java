package com.eventsphere.publicapi.home.service;

import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.publicapi.home.dto.PlatformStatsResponse;
import com.eventsphere.publicapi.home.dto.TenantSummaryResponse;
import com.eventsphere.publicapi.home.repository.PublicStatsRepository;
import com.eventsphere.superadmin.announcements.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

import java.util.List;

/**
 * Read-only query service for the public home/landing page.
 */
@Service
@Transactional(readOnly = true)
public class HomeQueryService {

    private final TenantRepository tenantRepository;
    private final PublicStatsRepository publicStatsRepository;
    private final AnnouncementRepository announcementRepository;

    public HomeQueryService(TenantRepository tenantRepository,
                            PublicStatsRepository publicStatsRepository,
                            AnnouncementRepository announcementRepository) {
        this.tenantRepository = tenantRepository;
        this.publicStatsRepository = publicStatsRepository;
        this.announcementRepository = announcementRepository;
    }

    /**
     * Fetches aggregate platform statistics for the landing page hero section.
     */
    public PlatformStatsResponse getPlatformStats() {
        long totalUniversities = tenantRepository.count();
        long totalEventsHosted = publicStatsRepository.countAllEvents();
        long totalTicketsSold = publicStatsRepository.countAllTicketsSold();

        return new PlatformStatsResponse(totalUniversities, totalEventsHosted, totalTicketsSold);
    }

    /**
     * Lists all active universities (tenants) for public display.
     */
    public List<TenantSummaryResponse> getActiveTenants() {
        return tenantRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(TenantSummaryResponse::from)
                .toList();
    }

    /**
     * Lists active announcements that have not expired.
     */
    public List<com.eventsphere.publicapi.home.dto.PublicAnnouncementResponse> getActiveAnnouncements() {
        return announcementRepository.findByActiveTrueAndExpiryDateGreaterThanEqualOrderByCreatedAtDesc(LocalDate.now())
                .stream()
                .map(com.eventsphere.publicapi.home.dto.PublicAnnouncementResponse::from)
                .toList();
    }

    /**
     * Retrieves a single active university by its slug (domain).
     */
    public TenantSummaryResponse getTenantBySlug(String slug) {
        return tenantRepository.findFirstByDomainIgnoreCase(slug)
                .filter(com.eventsphere.identity.entity.Tenant::isActive)
                .map(TenantSummaryResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("University not found"));
    }
}
