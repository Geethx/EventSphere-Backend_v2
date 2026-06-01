package com.eventsphere.notifications.listener;

import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.integration.email.EmailService;
import com.eventsphere.notifications.event.OrganizerApprovedEvent;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrganizerApprovalEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrganizerApprovalEventListener.class);

    private final UserRepository userRepository;
    private final EmailService emailService;

    public OrganizerApprovalEventListener(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrganizerApprovalEmail(OrganizerApprovedEvent event) {
        log.info("Handling OrganizerApprovalEmail for user: {}", event.userId());
        
        User user = userRepository.findById(event.userId()).orElse(null);
        if (user == null || user.getEmail() == null) {
            log.warn("User or user email not found for userId: {}", event.userId());
            return;
        }

        String email = user.getEmail();
        String subject;
        String body;

        String fullName = user.getFullName() != null && !user.getFullName().isBlank() 
                ? user.getFullName() 
                : "Organizer";

        if (event.approved()) {
            subject = "Welcome to EventSphere - Account Approved";
            body = """
                   <p>Hello %s,</p>
                   <p>Your organizer account has been approved. Welcome to EventSphere!</p>
                   <p>You can now log in and start creating events.</p>
                   <br/>
                   <p>Best regards,<br/>The EventSphere Team</p>
                   """.formatted(fullName);
        } else {
            subject = "EventSphere - Account Request Rejected";
            String reasonHtml = (event.reason() != null && !event.reason().isBlank())
                    ? "<p>Reason: <strong>" + event.reason() + "</strong></p>"
                    : "";
            
            body = """
                   <p>Hello %s,</p>
                   <p>We regret to inform you that your organizer account request has been rejected.</p>
                   %s
                   <br/>
                   <p>If you have any questions, please contact support.</p>
                   <br/>
                   <p>Best regards,<br/>The EventSphere Team</p>
                   """.formatted(fullName, reasonHtml);
        }

        try {
            emailService.sendHtmlEmail(email, subject, body);
        } catch (MessagingException e) {
            log.error("Failed to send organizer approval email to {}", email, e);
        }
    }
}
