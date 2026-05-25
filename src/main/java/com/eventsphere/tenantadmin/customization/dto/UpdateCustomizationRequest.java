package com.eventsphere.tenantadmin.customization.dto;

public record UpdateCustomizationRequest(
        String welcomeMessage,
        String primaryColor,
        String secondaryColor,
        String bannerImageUrl    // URL string; send null if uploading a file via multipart
) {}
