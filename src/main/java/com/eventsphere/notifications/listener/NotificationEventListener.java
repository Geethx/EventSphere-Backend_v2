package com.eventsphere.notifications.listener;

import com.eventsphere.integration.email.EmailService;
import com.eventsphere.notifications.entity.NotificationType;
import com.eventsphere.notifications.event.*;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final com.eventsphere.notifications.service.NotificationService notificationService;
    private final EmailService emailService;

    public NotificationEventListener(com.eventsphere.notifications.service.NotificationService notificationService, EmailService emailService) {
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleDisputeWarningEvent(DisputeWarningEvent event) {
        log.info("Handling DisputeWarningEvent for user: {}", event.organizerUserId());
        
        // 1. Send in-app notification
        notificationService.send(
                event.organizerUserId(),
                NotificationType.DISPUTE_WARNING,
                "Formal Warning Issued",
                "A formal warning has been issued regarding: " + event.subject(),
                event.disputeId()
        );

        // 2. Send email
        try {
            emailService.sendHtmlEmail(event.organizerEmail(), event.subject(), event.htmlBody());
        } catch (MessagingException e) {
            log.error("Failed to send dispute warning email to {}", event.organizerEmail(), e);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrganizerApprovedEvent(OrganizerApprovedEvent event) {
        log.info("Handling OrganizerApprovedEvent for user: {}", event.userId());
        NotificationType notifType = event.approved()
                ? NotificationType.ORGANIZER_APPROVED
                : NotificationType.ORGANIZER_REJECTED;
        String notifTitle = event.approved()
                ? "Your Organizer Registration is Approved"
                : "Your Organizer Registration was Rejected";
        String reasonStr = (event.reason() != null && !event.reason().isBlank())
                ? " Reason: " + event.reason() : "";
        
        notificationService.send(
                event.userId(), notifType, notifTitle,
                notifTitle + "." + reasonStr, null);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEventApprovedEvent(EventApprovedEvent event) {
        log.info("Handling EventApprovedEvent for user: {}", event.userId());
        NotificationType notifType = event.approved()
                ? NotificationType.EVENT_APPROVED
                : NotificationType.EVENT_REJECTED;
        String notifTitle = event.approved()
                ? "Event Approved: " + event.eventTitle()
                : "Event Rejected: " + event.eventTitle();
        String reasonStr = (event.reason() != null && !event.reason().isBlank())
                ? " Reason: " + event.reason() : "";

        notificationService.send(
                event.userId(), notifType, notifTitle,
                notifTitle + "." + reasonStr, null);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReceiptDispatchedEvent(ReceiptDispatchedEvent event) {
        log.info("Handling ReceiptDispatchedEvent for email: {}", event.purchaserEmail());
        try {
            emailService.sendHtmlEmailWithAttachments(
                    event.purchaserEmail(), event.subject(), event.htmlBody(), event.attachments());
        } catch (MessagingException e) {
            log.error("Failed to dispatch receipt to {}", event.purchaserEmail(), e);
        }
    }

    @EventListener
    public void handlePartnershipRequestedEvent(PartnershipRequestedEvent event) {
        log.info("Handling PartnershipRequestedEvent to super admin: {}", event.superAdminEmail());
        try {
            emailService.sendHtmlEmail(event.superAdminEmail(), event.subject(), event.htmlBody());
        } catch (MessagingException e) {
            log.error("Failed to send partnership request email to {}", event.superAdminEmail(), e);
        }
    }

    @EventListener
    public void handleAttendeeEmailEvent(AttendeeEmailEvent event) {
        log.info("Handling AttendeeEmailEvent for attendee: {}", event.attendeeEmail());
        try {
            emailService.sendHtmlEmail(event.attendeeEmail(), event.subject(), event.htmlBody());
        } catch (MessagingException e) {
            log.error("Failed to send attendee email to {}", event.attendeeEmail(), e);
        }
    }

    @EventListener
    @Async
    public void handleBroadcastRequestedEvent(BroadcastRequestedEvent event) {
        log.info("Handling BroadcastRequestedEvent for {} recipients", event.recipientEmails().size());
        for (String email : event.recipientEmails()) {
            try {
                emailService.sendHtmlEmail(email, event.subject(), event.htmlBody());
            } catch (MessagingException e) {
                log.error("Failed to send broadcast email to {}", email, e);
            }
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("Handling UserRegisteredEvent for email: {}", event.email());
        String subject = "Welcome to EventSphere!";
        String body = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:0;font-family:'Inter',sans-serif;background-color:#f1f5f9;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f1f5f9;padding:40px 20px;">
                    <tr>
                      <td align="center">
                        <table width="600" cellpadding="0" cellspacing="0" style="background-color:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 10px 25px -5px rgba(0,0,0,0.05);">
                          <tr>
                            <td style="background:linear-gradient(135deg, #1e3a8a 0%%, #4f46e5 100%%);padding:40px;text-align:center;">
                              <h2 style="color:#ffffff;font-size:32px;font-weight:800;margin:0;letter-spacing:-1px;">EventSphere</h2>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:40px;">
                              <h1 style="color:#0f172a;font-size:24px;font-weight:700;margin-top:0;margin-bottom:24px;">Welcome aboard, %s! 👋</h1>
                              <p style="color:#334155;font-size:16px;line-height:1.6;margin-top:0;">We are thrilled to have you join EventSphere. Your registration as a <strong>%s</strong> was successful.</p>
                              
                              <div style="background-color:#f8fafc;padding:24px;border-radius:12px;margin:32px 0;text-align:center;border:1px solid #e2e8f0;">
                                <p style="color:#1e293b;font-size:16px;line-height:1.6;margin-bottom:24px;margin-top:0;">Start exploring the platform to discover and manage incredible events.</p>
                                <a href="https://eventsphere.app" style="display:inline-block;background-color:#2563eb;color:#ffffff;padding:12px 24px;border-radius:8px;text-decoration:none;font-weight:600;font-size:16px;box-shadow:0 4px 6px -1px rgba(37,99,235,0.2);">Go to Dashboard</a>
                              </div>
                              
                              <p style="color:#64748b;font-size:15px;line-height:1.6;margin-bottom:0;">Need help? Reply to this email, and our support team will be right with you.</p>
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
                """.formatted(event.fullName() != null ? event.fullName() : "User", event.role());
        
        try {
            emailService.sendHtmlEmail(event.email(), subject, body);
        } catch (MessagingException e) {
            log.error("Failed to send welcome email to {}", event.email(), e);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleInvitationSentEvent(InvitationSentEvent event) {
        log.info("Handling InvitationSentEvent for email: {}", event.email());
        String subject = "You've been invited to join EventSphere";
        String body = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:0;font-family:'Inter',sans-serif;background-color:#f1f5f9;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f1f5f9;padding:40px 20px;">
                    <tr>
                      <td align="center">
                        <table width="600" cellpadding="0" cellspacing="0" style="background-color:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 10px 25px -5px rgba(0,0,0,0.05);">
                          <tr>
                            <td style="background:linear-gradient(135deg, #1e3a8a 0%%, #4f46e5 100%%);padding:40px;text-align:center;">
                              <h2 style="color:#ffffff;font-size:32px;font-weight:800;margin:0;letter-spacing:-1px;">EventSphere</h2>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:40px;">
                              <h1 style="color:#0f172a;font-size:24px;font-weight:700;margin-top:0;margin-bottom:24px;">You've been invited! ✉️</h1>
                              <p style="color:#334155;font-size:16px;line-height:1.6;margin-top:0;"><strong>%s</strong> has invited you to join their team on EventSphere as a <strong>%s</strong>.</p>
                              
                              <div style="background-color:#f8fafc;padding:32px;border-radius:12px;margin:32px 0;text-align:center;border:1px solid #e2e8f0;">
                                <p style="color:#1e293b;font-size:16px;line-height:1.6;margin-bottom:24px;margin-top:0;">Click the button below to accept the invitation and securely set up your account.</p>
                                <a href="%s" style="display:inline-block;background-color:#2563eb;color:#ffffff;padding:14px 28px;border-radius:8px;text-decoration:none;font-weight:600;font-size:16px;box-shadow:0 4px 6px -1px rgba(37,99,235,0.2);">Accept Invitation</a>
                                <p style="color:#64748b;font-size:13px;line-height:1.6;margin-top:24px;margin-bottom:0;">If the button doesn't work, copy and paste this link into your browser:<br/>
                                <a href="%s" style="color:#2563eb;word-break:break-all;">%s</a></p>
                              </div>
                              
                              <p style="color:#64748b;font-size:15px;line-height:1.6;margin-bottom:0;">If you're not expecting this invitation, you can safely ignore this email.</p>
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
                """.formatted(event.inviterName(), event.role(), event.actionLink(), event.actionLink(), event.actionLink());
        
        try {
            emailService.sendHtmlEmail(event.email(), subject, body);
        } catch (MessagingException e) {
            log.error("Failed to send invitation email to {}", event.email(), e);
        }
    }
}
