package com.eventsphere.notifications.event;

import java.util.Set;

public record BroadcastRequestedEvent(
        Set<String> recipientEmails,
        String subject,
        String htmlBody
) {}
