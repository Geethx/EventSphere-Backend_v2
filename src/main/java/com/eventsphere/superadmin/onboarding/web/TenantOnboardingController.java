package com.eventsphere.superadmin.onboarding.web;

import com.eventsphere.superadmin.onboarding.application.command.OnboardTenantCommand;
import com.eventsphere.superadmin.onboarding.application.command.OnboardTenantCommandHandler;
import com.eventsphere.identity.entity.Tenant;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/superadmin/tenants")
public class TenantOnboardingController {

    private final OnboardTenantCommandHandler handler;

    public TenantOnboardingController(OnboardTenantCommandHandler handler) {
        this.handler = handler;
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
