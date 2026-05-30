package com.eventsphere.notifications.event;

import com.eventsphere.identity.entity.Role;

public record UserRegisteredEvent(
        String email,
        String fullName,
        Role role
) {}
