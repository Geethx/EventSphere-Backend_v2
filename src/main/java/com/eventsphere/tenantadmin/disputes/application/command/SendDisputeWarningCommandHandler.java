package com.eventsphere.tenantadmin.disputes.application.command;

import com.eventsphere.integration.email.EmailService;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.tenantadmin.disputes.entity.Dispute;
import com.eventsphere.tenantadmin.disputes.entity.TargetType;
import com.eventsphere.tenantadmin.disputes.repository.DisputeRepository;
import com.eventsphere.notifications.event.DisputeWarningEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

/**
 * CQRS Command: Sends a formal warning email (via Google SMTP) to the organizer
 * associated with an open dispute, and fires an in-app notification.
 */
@Service
public class SendDisputeWarningCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(SendDisputeWarningCommandHandler.class);

    private final DisputeRepository disputeRepository;
    private final OrganizerRepository organizerRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    public SendDisputeWarningCommandHandler(
            DisputeRepository disputeRepository,
            OrganizerRepository organizerRepository,
            EventRepository eventRepository,
            UserRepository userRepository,
            org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.disputeRepository = disputeRepository;
        this.organizerRepository = organizerRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void handle(UUID disputeId, UUID tenantId) {
        Dispute dispute = disputeRepository.findByIdAndTenantId(disputeId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Dispute not found or does not belong to your tenant"));

        UUID organizerId;
        if (dispute.getTargetType() == TargetType.EVENT) {
            var event = eventRepository.findById(dispute.getTargetId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
            organizerId = event.getOrganizer().getId();
        } else {
            organizerId = dispute.getTargetId();
        }

        Organizer organizer = organizerRepository.findById(organizerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer associated with this dispute not found"));

        // Resolve the organizer's user account to get their email
        Optional<User> userOpt = userRepository.findById(organizer.getUserId());
        String recipientEmail = userOpt.map(User::getEmail)
                .orElse(organizer.getContactEmail());

        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Organizer has no reachable email address");
        }

        String subject = "[EventSphere] Formal Warning Regarding: " + dispute.getReason();
        String htmlBody = buildWarningEmailHtml(
                organizer.getOrganizationName(),
                dispute.getReason(),
                dispute.getDescription());

        // Publish event for email and notification
        userOpt.ifPresent(u -> {
            DisputeWarningEvent event = new DisputeWarningEvent(
                    u.getId(),
                    recipientEmail,
                    subject,
                    htmlBody,
                    dispute.getId()
            );
            eventPublisher.publishEvent(event);
        });
    }

    private String buildWarningEmailHtml(String orgName, String subject, String description) {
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
                              <h1 style="color:#b91c1c;font-size:24px;font-weight:700;margin-top:0;margin-bottom:24px;">Formal Warning Notice</h1>
                              <p style="color:#334155;font-size:16px;line-height:1.6;margin-top:0;">Dear <strong>%s</strong>,</p>
                              <p style="color:#334155;font-size:16px;line-height:1.6;">A dispute has been raised against your organizer account by a platform user. After review, the university administration has issued this formal warning.</p>
                              
                              <div style="background-color:#fef2f2;border-left:4px solid #ef4444;padding:24px;border-radius:0 12px 12px 0;margin:24px 0;">
                                <p style="color:#7f1d1d;font-size:16px;font-weight:600;margin-top:0;margin-bottom:8px;">Dispute Subject: %s</p>
                                <p style="color:#991b1b;font-size:15px;line-height:1.5;margin:0;">%s</p>
                              </div>
                              
                              <p style="color:#334155;font-size:16px;line-height:1.6;">Continued violations of the EventSphere community guidelines may result in suspension of your organizer account. Please take corrective action.</p>
                              <p style="color:#64748b;font-size:15px;line-height:1.6;">If you believe this is a mistake, please contact your university's EventSphere administrator.</p>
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
                """.formatted(orgName, subject, description != null ? description : "N/A");
    }
}
