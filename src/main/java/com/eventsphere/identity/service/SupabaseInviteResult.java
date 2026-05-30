package com.eventsphere.identity.service;

import java.util.UUID;

public record SupabaseInviteResult(UUID userId, String actionLink) {
}
