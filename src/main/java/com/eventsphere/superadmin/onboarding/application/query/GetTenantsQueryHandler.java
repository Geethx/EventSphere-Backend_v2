package com.eventsphere.superadmin.onboarding.application.query;

import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.superadmin.onboarding.web.TenantSummaryDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CQRS Query Handler — fetches all tenants and maps them to the
 * {@link TenantSummaryDto} read model.
 *
 * <p>Follows the same pattern as
 * {@code com.eventsphere.superadmin.payouts.application.query.GetPayoutsQueryHandler}.
 */
@Service
public class GetTenantsQueryHandler {

    private final TenantRepository tenantRepository;

    public GetTenantsQueryHandler(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    /**
     * Returns all tenants ordered alphabetically by name.
     * Uses {@code findAll()} rather than the active-only query so Super Admins
     * can see inactive tenants too.
     */
    @Transactional(readOnly = true)
    public List<TenantSummaryDto> handle() {
        return tenantRepository.findAll()
                .stream()
                .map(TenantSummaryDto::from)
                .toList();
    }
}
