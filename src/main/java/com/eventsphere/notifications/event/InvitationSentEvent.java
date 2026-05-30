package com.eventsphere.notifications.event;

import com.eventsphere.identity.entity.Role;

public record InvitationSentEvent(
        String email,
        String actionLink,
        Role role,
        String inviterName
) {}
