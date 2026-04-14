package com.eventsphere.domain.dto;

import java.util.List;

public record TenantSettingsDto(
    String name,
    String domain,
    String contactEmail,
    String address,
    String primaryColor,
    String secondaryColor,
    String bannerImageUrl,
    String welcomeMessage,
    List<FacultyDto> faculties
) {}
