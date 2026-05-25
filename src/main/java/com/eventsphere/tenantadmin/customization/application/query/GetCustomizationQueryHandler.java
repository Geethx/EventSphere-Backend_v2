package com.eventsphere.tenantadmin.customization.application.query;

import com.eventsphere.identity.entity.Tenant;
import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.tenantadmin.customization.dto.TenantCustomizationDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Query: Fetches the portal customization settings for a tenant.
 */
@Service
public class GetCustomizationQueryHandler {

    private final TenantRepository tenantRepository;

    public GetCustomizationQueryHandler(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public TenantCustomizationDto handle(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));

        return new TenantCustomizationDto(
                tenant.getWelcomeMessage(),
                tenant.getPrimaryColor(),
                tenant.getSecondaryColor(),
                tenant.getBannerImageUrl(),
                tenant.getLogoUrl()
        );
    }
}
