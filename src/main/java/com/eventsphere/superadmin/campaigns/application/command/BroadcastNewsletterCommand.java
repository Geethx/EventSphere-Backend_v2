package com.eventsphere.superadmin.campaigns.application.command;

import com.eventsphere.superadmin.campaigns.web.NewsletterGenerationRequest;

public record BroadcastNewsletterCommand(NewsletterGenerationRequest request) {
}
