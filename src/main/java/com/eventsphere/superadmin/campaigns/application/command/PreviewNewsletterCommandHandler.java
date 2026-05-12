package com.eventsphere.superadmin.campaigns.application.command;

import com.eventsphere.superadmin.campaigns.web.CampaignPreviewResponse;
import org.springframework.stereotype.Service;

@Service
public class PreviewNewsletterCommandHandler {

    public CampaignPreviewResponse handle(PreviewNewsletterCommand command) {
        // Generating HTML preview for frontend based on date range
        String html = generateNewsletterHtml(command);
        return new CampaignPreviewResponse(html);
    }

    public String generateNewsletterHtml(PreviewNewsletterCommand command) {
        String msg = command.request().getCustomMessage() != null ? command.request().getCustomMessage() : "Here are the top events for the week!";
        
        return """
                <div style="font-family: sans-serif; max-width: 600px; margin: auto; padding: 32px; background: #0f172a; color: #f8fafc; border-radius: 16px;">
                  <h1 style="font-size: 24px; font-weight: bold; margin-bottom: 8px;">EventSphere Weekly Newsletter \uD83D\uDCE3</h1>
                  <p style="color: #94a3b8;">From: %s to %s</p>
                  <div style="margin: 24px 0; padding: 16px; background: #1e293b; border-radius: 8px;">
                      <p style="font-size: 16px; line-height: 1.5; margin: 0;">%s</p>
                  </div>
                  <h2 style="font-size: 20px; font-weight: bold; margin-top: 24px;">Upcoming Highlights</h2>
                  <p style="color: #475569;">[Dynamic Event List will be rendered here based on active events]</p>
                  <hr style="border-color: #1e293b; margin: 24px 0;">
                  <p style="color: #475569; font-size: 12px;">\u00A9 2026 EventSphere. All rights reserved.</p>
                </div>
                """.formatted(command.request().getStartDate(), command.request().getEndDate(), msg);
    }
}
