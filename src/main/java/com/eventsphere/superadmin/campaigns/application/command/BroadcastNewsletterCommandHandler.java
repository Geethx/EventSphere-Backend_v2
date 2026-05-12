package com.eventsphere.superadmin.campaigns.application.command;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class BroadcastNewsletterCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(BroadcastNewsletterCommandHandler.class);

    private final JavaMailSender mailSender;
    private final PreviewNewsletterCommandHandler previewHandler;

    @Value("${spring.mail.username:noreply@eventsphere.app}")
    private String fromEmail;

    public BroadcastNewsletterCommandHandler(JavaMailSender mailSender, PreviewNewsletterCommandHandler previewHandler) {
        this.mailSender = mailSender;
        this.previewHandler = previewHandler;
    }

    public void handle(BroadcastNewsletterCommand command) {
        log.info("Broadcasting Weekly Newsletter: {} to {}", command.request().getStartDate(), command.request().getEndDate());

        try {
            // Generating same HTML used for preview
            String html = previewHandler.generateNewsletterHtml(new PreviewNewsletterCommand(command.request()));

            // Broadcast logic (Simulated here. In real scenario, loop users and send in batches using a queue/worker)
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(fromEmail); // Just send to platform admin as dummy for now
            helper.setSubject("EventSphere Weekly Newsletter");
            helper.setText(html, true);
            mailSender.send(msg);

        } catch (Exception e) {
            log.error("Broadcast failed: {}", e.getMessage());
            throw new RuntimeException("Failed to dispatch newsletter broadcast", e);
        }
    }
}
