package com.eventsphere.tenantadmin.disputes.application.command;

import com.eventsphere.integration.email.EmailService;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.notifications.entity.NotificationType;
import com.eventsphere.notifications.service.NotificationService;
import com.eventsphere.tenantadmin.disputes.entity.OrganizerDispute;
import com.eventsphere.tenantadmin.disputes.repository.OrganizerDisputeRepository;
import jakarta.mail.MessagingException;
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

    private final OrganizerDisputeRepository disputeRepository;
    private final OrganizerRepository organizerRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public SendDisputeWarningCommandHandler(
            OrganizerDisputeRepository disputeRepository,
            OrganizerRepository organizerRepository,
            UserRepository userRepository,
            EmailService emailService,
            NotificationService notificationService) {
        this.disputeRepository = disputeRepository;
        this.organizerRepository = organizerRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }

    @Transactional
    public void handle(UUID disputeId, UUID tenantId) {
        OrganizerDispute dispute = disputeRepository.findByIdAndTenantId(disputeId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Dispute not found or does not belong to your tenant"));

        Organizer organizer = organizerRepository.findById(dispute.getOrganizerId())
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

        String subject = "[EventSphere] Formal Warning Regarding: " + dispute.getSubject();
        String htmlBody = buildWarningEmailHtml(
                organizer.getOrganizationName(),
                dispute.getSubject(),
                dispute.getDescription());

        try {
            emailService.sendHtmlEmail(recipientEmail, subject, htmlBody);
        } catch (MessagingException ex) {
            log.error("Failed to send dispute warning email to {}: {}", recipientEmail, ex.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to send warning email. Please try again later.");
        }

        // In-app notification to the organizer
        userOpt.ifPresent(u -> notificationService.send(
                u.getId(),
                NotificationType.DISPUTE_WARNING,
                "Formal Warning Issued",
                "A formal warning has been issued regarding: " + dispute.getSubject(),
                dispute.getId()
        ));
    }

    private String buildWarningEmailHtml(String orgName, String subject, String description) {
        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family:sans-serif;color:#333;max-width:600px;margin:auto">
                  <div style="background:#1e40af;padding:24px;border-radius:8px 8px 0 0">
                    <h1 style="color:#fff;margin:0">EventSphere — Formal Warning</h1>
                  </div>
                  <div style="padding:24px;border:1px solid #e5e7eb;border-top:none;border-radius:0 0 8px 8px">
                    <p>Dear <strong>%s</strong>,</p>
                    <p>A dispute has been raised against your organizer account by a platform user.
                       After review, the university administration has issued this formal warning.</p>
                    <hr>
                    <p><strong>Dispute Subject:</strong> %s</p>
                    <p><strong>Details:</strong> %s</p>
                    <hr>
                    <p>Continued violations of the EventSphere community guidelines may result
                       in suspension of your organizer account. Please take corrective action.</p>
                    <p>If you believe this is a mistake, please contact your university's EventSphere administrator.</p>
                    <br>
                    <p>— The EventSphere Platform</p>
                  </div>
                </body>
                </html>
                """.formatted(orgName, subject, description != null ? description : "N/A");
    }
}
