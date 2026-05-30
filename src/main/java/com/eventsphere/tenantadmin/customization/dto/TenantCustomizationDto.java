package com.eventsphere.tenantadmin.customization.dto;

public record TenantCustomizationDto(
        String welcomeMessage,
        String primaryColor,
        String secondaryColor,
        String bannerImageUrl,
        String logoUrl
) {}
