package com.eventsphere.publicapi.contact.service;

import com.eventsphere.notifications.event.PartnershipRequestedEvent;
import com.eventsphere.publicapi.contact.dto.ContactRequest;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Command service for the public "Contact Us" form.
 * Formats the submission as a branded HTML email and dispatches it
 * to the Super Admin's configured email address via an application event.
 */
@Service
public class ContactCommandService {

    private static final Logger log = LoggerFactory.getLogger(ContactCommandService.class);

    private final org.springframework.context.ApplicationEventPublisher eventPublisher;
    private final com.eventsphere.publicapi.contact.repository.PartnershipRequestRepository partnershipRequestRepository;
    private final com.eventsphere.publicapi.contact.repository.ContactMessageRepository contactMessageRepository;

    @Value("${eventsphere.admin.email:admin@eventsphere.app}")
    private String superAdminEmail;

    public ContactCommandService(org.springframework.context.ApplicationEventPublisher eventPublisher, 
                                 com.eventsphere.publicapi.contact.repository.PartnershipRequestRepository partnershipRequestRepository,
                                 com.eventsphere.publicapi.contact.repository.ContactMessageRepository contactMessageRepository) {
        this.eventPublisher = eventPublisher;
        this.partnershipRequestRepository = partnershipRequestRepository;
        this.contactMessageRepository = contactMessageRepository;
    }

    /**
     * Formats the contact form as a branded HTML email and sends it to the Super Admin.
     *
     * @param request validated contact form data
     * @throws MessagingException if the email cannot be sent
     */
    public void submitContactForm(ContactRequest request) throws MessagingException {
        String subject = "[EventSphere Contact] " + request.subject().getDisplayName()
                + " — from " + request.firstName() + " " + request.lastName();

        String htmlBody = buildHtmlEmail(request);

        var entity = new com.eventsphere.publicapi.contact.entity.ContactMessage();
        entity.setFirstName(request.firstName());
        entity.setLastName(request.lastName());
        entity.setEmail(request.email());
        entity.setSubject(request.subject().getDisplayName());
        entity.setMessage(request.message());
        
        contactMessageRepository.save(entity);

        log.info("Publishing contact form event for {} from {} ({})",
                superAdminEmail, request.email(), request.subject());

        eventPublisher.publishEvent(new PartnershipRequestedEvent(superAdminEmail, subject, htmlBody));
    }

    /**
     * Saves a new partnership request to the database.
     * Optionally, sends an email notification to the Super Admin.
     */
    public void submitPartnershipRequest(com.eventsphere.publicapi.contact.dto.PartnershipSubmissionRequest request) throws MessagingException {
        var entity = new com.eventsphere.publicapi.contact.entity.PartnershipRequest();
        entity.setUniversityName(request.universityName());
        entity.setRepresentativeName(request.representativeName());
        entity.setDesignation(request.designation());
        entity.setOfficialEmail(request.officialEmail());
        entity.setPhoneNumber(request.phoneNumber());
        entity.setMessage(request.message());
        
        partnershipRequestRepository.save(entity);
        
        log.info("Saved new partnership request from {} for {}", request.officialEmail(), request.universityName());
        
        // Also publish an event to send an email notification
        String subject = "[EventSphere Partnership] Request from " + request.universityName();
        String htmlBody = buildPartnershipHtmlEmail(request);
        eventPublisher.publishEvent(new PartnershipRequestedEvent(superAdminEmail, subject, htmlBody));
    }

    // ── HTML Template ────────────────────────────────────────────────────────

    private String buildHtmlEmail(ContactRequest req) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="margin:0; padding:0; background-color:#f4f4f7; font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;">
                    <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f4f4f7; padding:40px 0;">
                        <tr>
                            <td align="center">
                                <table role="presentation" width="600" cellpadding="0" cellspacing="0"
                                       style="background-color:#ffffff; border-radius:12px; overflow:hidden; box-shadow:0 4px 12px rgba(0,0,0,0.08);">
                                    <!-- Header -->
                                    <tr>
                                        <td style="background: linear-gradient(135deg, #6366f1 0%%, #8b5cf6 100%%); padding:32px 40px;">
                                            <h1 style="color:#ffffff; margin:0; font-size:22px; font-weight:600;">
                                                📩 New Contact Form Submission
                                            </h1>
                                            <p style="color:#e0e7ff; margin:8px 0 0; font-size:14px;">
                                                EventSphere Platform
                                            </p>
                                        </td>
                                    </tr>
                                    <!-- Body -->
                                    <tr>
                                        <td style="padding:32px 40px;">
                                            <table role="presentation" width="100%%" cellpadding="0" cellspacing="0">
                                                <tr>
                                                    <td style="padding:12px 0; border-bottom:1px solid #e5e7eb;">
                                                        <span style="color:#6b7280; font-size:13px; text-transform:uppercase; letter-spacing:0.5px;">Name</span><br>
                                                        <span style="color:#111827; font-size:16px; font-weight:500;">%s %s</span>
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <td style="padding:12px 0; border-bottom:1px solid #e5e7eb;">
                                                        <span style="color:#6b7280; font-size:13px; text-transform:uppercase; letter-spacing:0.5px;">Email</span><br>
                                                        <a href="mailto:%s" style="color:#6366f1; font-size:16px; text-decoration:none;">%s</a>
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <td style="padding:12px 0; border-bottom:1px solid #e5e7eb;">
                                                        <span style="color:#6b7280; font-size:13px; text-transform:uppercase; letter-spacing:0.5px;">Subject</span><br>
                                                        <span style="display:inline-block; background:#eef2ff; color:#4338ca; padding:4px 12px; border-radius:20px; font-size:14px; font-weight:500; margin-top:4px;">
                                                            %s
                                                        </span>
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <td style="padding:12px 0;">
                                                        <span style="color:#6b7280; font-size:13px; text-transform:uppercase; letter-spacing:0.5px;">Message</span><br>
                                                        <div style="background:#f9fafb; border-radius:8px; padding:16px; margin-top:8px; color:#374151; font-size:15px; line-height:1.6;">
                                                            %s
                                                        </div>
                                                    </td>
                                                </tr>
                                            </table>
                                        </td>
                                    </tr>
                                    <!-- Footer -->
                                    <tr>
                                        <td style="background-color:#f9fafb; padding:20px 40px; text-align:center; border-top:1px solid #e5e7eb;">
                                            <p style="color:#9ca3af; font-size:12px; margin:0;">
                                                This email was sent from the EventSphere public contact form.
                                            </p>
                                        </td>
                                    </tr>
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(
                escapeHtml(req.firstName()),
                escapeHtml(req.lastName()),
                escapeHtml(req.email()),
                escapeHtml(req.email()),
                escapeHtml(req.subject().getDisplayName()),
                escapeHtml(req.message()).replace("\n", "<br>")
        );
    }

    private String buildPartnershipHtmlEmail(com.eventsphere.publicapi.contact.dto.PartnershipSubmissionRequest req) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="margin:0; padding:0; background-color:#f4f4f7; font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;">
                    <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f4f4f7; padding:40px 0;">
                        <tr>
                            <td align="center">
                                <table role="presentation" width="600" cellpadding="0" cellspacing="0"
                                       style="background-color:#ffffff; border-radius:12px; overflow:hidden; box-shadow:0 4px 12px rgba(0,0,0,0.08);">
                                    <tr>
                                        <td style="background: linear-gradient(135deg, #6366f1 0%%, #8b5cf6 100%%); padding:32px 40px;">
                                            <h1 style="color:#ffffff; margin:0; font-size:22px; font-weight:600;">
                                                🤝 New Partnership Request
                                            </h1>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding:32px 40px;">
                                            <p><b>University:</b> %s</p>
                                            <p><b>Representative:</b> %s</p>
                                            <p><b>Designation:</b> %s</p>
                                            <p><b>Email:</b> %s</p>
                                            <p><b>Phone:</b> %s</p>
                                            <p><b>Message:</b><br>%s</p>
                                        </td>
                                    </tr>
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(
                escapeHtml(req.universityName()),
                escapeHtml(req.representativeName()),
                escapeHtml(req.designation()),
                escapeHtml(req.officialEmail()),
                escapeHtml(req.phoneNumber()),
                escapeHtml(req.message()).replace("\n", "<br>")
        );
    }

    /**
     * Basic HTML entity escaping to prevent injection in the email body.
     */
    private static String escapeHtml(String input) {
        if (input == null) return "";
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
