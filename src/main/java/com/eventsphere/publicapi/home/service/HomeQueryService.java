package com.eventsphere.publicapi.home.service;

import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.publicapi.home.dto.PlatformStatsResponse;
import com.eventsphere.publicapi.home.dto.TenantSummaryResponse;
import com.eventsphere.publicapi.home.repository.PublicStatsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read-only query service for the public home/landing page.
 */
@Service
@Transactional(readOnly = true)
public class HomeQueryService {

    private final TenantRepository tenantRepository;
    private final PublicStatsRepository publicStatsRepository;

    public HomeQueryService(TenantRepository tenantRepository,
                            PublicStatsRepository publicStatsRepository) {
        this.tenantRepository = tenantRepository;
        this.publicStatsRepository = publicStatsRepository;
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
}
