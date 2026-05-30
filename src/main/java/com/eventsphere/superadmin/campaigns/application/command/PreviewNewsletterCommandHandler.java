package com.eventsphere.superadmin.campaigns.application.command;

import com.eventsphere.superadmin.campaigns.web.CampaignPreviewResponse;
import org.springframework.stereotype.Service;

@Service
public class PreviewNewsletterCommandHandler {

    private final com.eventsphere.organizer.events.repository.EventRepository eventRepository;

    public PreviewNewsletterCommandHandler(com.eventsphere.organizer.events.repository.EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public CampaignPreviewResponse handle(PreviewNewsletterCommand command) {
        // Generating HTML preview for frontend based on date range
        String html = generateNewsletterHtml(command);
        return new CampaignPreviewResponse(html);
    }

    public String generateNewsletterHtml(PreviewNewsletterCommand command) {
        String msg = command.request().getCustomMessage() != null ? command.request().getCustomMessage() : "Here are the top events for the week!";
        
        java.util.List<com.eventsphere.organizer.events.entity.Event> events = eventRepository.findByStatusAndEventDateBetween(
            com.eventsphere.organizer.events.entity.EventStatus.PUBLISHED,
            command.request().getStartDate().atStartOfDay(),
            command.request().getEndDate().plusDays(1).atStartOfDay()
        );

        StringBuilder eventsHtml = new StringBuilder();
        if (events.isEmpty()) {
            eventsHtml.append("<p style=\"color: #475569;\">No major events scheduled for this period yet. Stay tuned!</p>");
        } else {
            for (com.eventsphere.organizer.events.entity.Event e : events) {
                eventsHtml.append(String.format(
                    "<div style=\"margin-bottom: 16px; padding: 16px; background: #1e293b; border-radius: 8px;\">" +
                    "<h3 style=\"margin-top: 0; margin-bottom: 8px; color: #f8fafc;\">%s</h3>" +
                    "<p style=\"color: #94a3b8; font-size: 14px; margin: 4px 0;\">%s \u2022 %s</p>" +
                    "<p style=\"color: #cbd5e1; font-size: 14px;\">%s</p>" +
                    "</div>",
                    e.getTitle(),
                    e.getEventDate().toString(),
                    e.getLocation() != null ? e.getLocation() : "TBA",
                    e.getDescription() != null ? (e.getDescription().length() > 100 ? e.getDescription().substring(0, 100) + "..." : e.getDescription()) : ""
                ));
            }
        }

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:0;font-family:'Inter',sans-serif;background-color:#f1f5f9;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f1f5f9;padding:40px 20px;">
                    <tr>
                      <td align="center">
                        <table width="600" cellpadding="0" cellspacing="0" style="background-color:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 10px 25px -5px rgba(0,0,0,0.05);">
                          <tr>
                            <td style="background:linear-gradient(135deg, #1e3a8a 0%%, #4f46e5 100%%);padding:32px 40px;text-align:center;">
                              <h2 style="color:#ffffff;font-size:28px;font-weight:800;margin:0;letter-spacing:-0.5px;">EventSphere</h2>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:40px;">
                              <h1 style="color:#0f172a;font-size:24px;font-weight:700;margin-top:0;margin-bottom:8px;">Weekly Newsletter 📣</h1>
                              <p style="color:#64748b;margin-top:0;margin-bottom:24px;">From: %s to %s</p>
                              <div style="background-color:#f8fafc;padding:24px;border-radius:12px;margin-bottom:32px;">
                                <p style="font-size:16px;line-height:1.6;margin:0;color:#334155;">%s</p>
                              </div>
                              <h2 style="color:#0f172a;font-size:20px;font-weight:700;margin-top:0;margin-bottom:16px;">Upcoming Highlights</h2>
                              %s
                            </td>
                          </tr>
                          <tr>
                            <td style="background-color:#f8fafc;padding:24px 40px;text-align:center;border-top:1px solid #e2e8f0;">
                              <p style="color:#94a3b8;font-size:12px;margin:0;">&copy; 2026 EventSphere. All rights reserved.</p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(command.request().getStartDate(), command.request().getEndDate(), msg, eventsHtml.toString());
    }
}
