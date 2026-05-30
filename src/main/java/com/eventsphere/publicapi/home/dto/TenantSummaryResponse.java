package com.eventsphere.publicapi.home.dto;

import com.eventsphere.identity.entity.Tenant;

import java.util.UUID;

/**
 * Lightweight public view of a university (tenant).
 */
public record TenantSummaryResponse(
        UUID id,
        String name,
        String domain,
        String logoUrl,
        String coverImageUrl,
        String slug,
        String location,
        String description,
        String primaryColor,
        String contactEmail,
        java.util.Set<String> allowedDomains
) {

    public static TenantSummaryResponse from(Tenant t) {
        return new TenantSummaryResponse(
                t.getId(),
                t.getName(),
                t.getDomain(),
                t.getLogoUrl(),
                t.getBannerImageUrl(),
                t.getDomain(), // map domain to slug
                t.getAddress(), // map address to location
                t.getWelcomeMessage(), // map welcome message to description
                t.getPrimaryColor(),
                t.getContactEmail(),
                t.getAllowedDomains() != null ? new java.util.HashSet<>(t.getAllowedDomains()) : new java.util.HashSet<>()
        );
    }
}
