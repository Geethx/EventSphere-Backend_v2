package com.eventsphere.superadmin.onboarding.web;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.superadmin.onboarding.application.command.OnboardTenantCommand;
import com.eventsphere.superadmin.onboarding.application.command.OnboardTenantCommandHandler;
import com.eventsphere.superadmin.onboarding.application.query.GetTenantsQueryHandler;
import com.eventsphere.identity.entity.Tenant;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequestMapping("/api/v1/superadmin/tenants")
public class TenantOnboardingController {

    private final OnboardTenantCommandHandler handler;
    private final GetTenantsQueryHandler getTenantsQueryHandler;

    public TenantOnboardingController(OnboardTenantCommandHandler handler,
                                      GetTenantsQueryHandler getTenantsQueryHandler) {
        this.handler = handler;
        this.getTenantsQueryHandler = getTenantsQueryHandler;
    }

    /**
     * GET /api/v1/superadmin/tenants
     * Returns all tenants (active and inactive) for the Super Admin dashboard.
     */
    @GetMapping
    public List<TenantSummaryDto> getAllTenants() {
        return getTenantsQueryHandler.handle();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Tenant onboardTenant(
            @RequestParam("universityName") String universityName,
            @RequestParam("domain") String domain,
            @RequestParam(value = "primaryColor", required = false) String primaryColor,
            @RequestParam("adminEmail") String adminEmail,
            @RequestParam("adminFullName") String adminFullName,
            @RequestParam("adminDesignation") String adminDesignation,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {

        OnboardTenantCommand command = new OnboardTenantCommand(
                universityName, domain, primaryColor, adminEmail, adminFullName, adminDesignation, logo
        );
        return handler.handle(command);
    }
}
