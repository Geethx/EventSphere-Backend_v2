package com.eventsphere.superadmin.campaigns.application.command;

import com.eventsphere.notifications.event.BroadcastRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class BroadcastNewsletterCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(BroadcastNewsletterCommandHandler.class);

    private final ApplicationEventPublisher eventPublisher;
    private final PreviewNewsletterCommandHandler previewHandler;
    private final com.eventsphere.identity.repository.UserRepository userRepository;

    public BroadcastNewsletterCommandHandler(ApplicationEventPublisher eventPublisher, PreviewNewsletterCommandHandler previewHandler, com.eventsphere.identity.repository.UserRepository userRepository) {
        this.eventPublisher = eventPublisher;
        this.previewHandler = previewHandler;
        this.userRepository = userRepository;
    }

    public void handle(BroadcastNewsletterCommand command) {
        log.info("Broadcasting Weekly Newsletter: {} to {}", command.request().getStartDate(), command.request().getEndDate());

        try {
            String html = previewHandler.generateNewsletterHtml(new PreviewNewsletterCommand(command.request()));

            java.util.Set<String> recipientEmails = new java.util.HashSet<>();
            if (command.request().getAdditionalRecipients() != null) {
                for (String email : command.request().getAdditionalRecipients()) {
                    if (email != null && !email.trim().isEmpty()) {
                        String cleanEmail = email.trim();
                        recipientEmails.add(cleanEmail);
                        log.info("Adding additional recipient: {}", cleanEmail);
                    }
                }
            }

            java.util.List<com.eventsphere.identity.entity.User> subscribedUsers = userRepository.findByStatusAndNotificationPreferencesMarketingEmailsEnabledTrue(com.eventsphere.identity.entity.UserStatus.ACTIVE);
            for (com.eventsphere.identity.entity.User u : subscribedUsers) {
                recipientEmails.add(u.getEmail());
            }

            eventPublisher.publishEvent(new BroadcastRequestedEvent(recipientEmails, "EventSphere Weekly Newsletter", html));

            log.info("Newsletter event published for {} total recipients", recipientEmails.size());

        } catch (Exception e) {
            log.error("Broadcast failed: {}", e.getMessage());
            throw new RuntimeException("Failed to dispatch newsletter broadcast", e);
        }
    }
}
