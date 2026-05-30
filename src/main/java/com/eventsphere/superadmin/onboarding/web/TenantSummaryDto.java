package com.eventsphere.superadmin.onboarding.web;

import com.eventsphere.identity.entity.Tenant;

import java.util.UUID;

/**
 * Read-only projection returned by GET /api/v1/superadmin/tenants.
 * Mapped directly from the {@link Tenant} entity — no JPA lazy fields.
 */
public record TenantSummaryDto(
        UUID   id,
        String name,
        String domain,
        String contactEmail,
        boolean active,
        String logoUrl,
        String primaryColor
) {
    /** Factory method — keeps mapping logic out of the query handler. */
    public static TenantSummaryDto from(Tenant t) {
        return new TenantSummaryDto(
                t.getId(),
                t.getName(),
                t.getDomain(),
                t.getContactEmail(),
                t.isActive(),
                t.getLogoUrl(),
                t.getPrimaryColor()
        );
    }
}
