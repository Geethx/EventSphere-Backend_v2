package com.eventsphere.superadmin.onboarding.application.command;

import org.springframework.web.multipart.MultipartFile;

public record OnboardTenantCommand(
        String universityName,
        String domain,
        String primaryColor,
        String adminEmail,
        String adminFullName,
        String adminDesignation,
        MultipartFile logo
) {
}
