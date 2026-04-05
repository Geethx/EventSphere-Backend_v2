package com.eventsphere.identity.dto;

import java.util.UUID;

public record TenantPublicDto(UUID id, String name, String domain) {}
