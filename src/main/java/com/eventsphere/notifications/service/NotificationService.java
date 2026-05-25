package com.eventsphere.notifications.service;

import com.eventsphere.notifications.entity.Notification;
import com.eventsphere.notifications.entity.NotificationType;
import com.eventsphere.notifications.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Shared service for creating in-app notifications.
 * Other modules (approvals, disputes, etc.) call this to dispatch
 * notifications without coupling to the notifications package internals.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Persists a new notification for the given user.
     * Runs asynchronously so callers are not blocked on DB write.
     *
     * @param userId      Supabase user UUID of the recipient
     * @param type        notification category
     * @param title       short heading
     * @param message     full notification body
     * @param referenceId optional UUID of the related domain object
     */
    @Async
    @Transactional
    public void send(UUID userId, NotificationType type, String title,
                     String message, UUID referenceId) {
        try {
            Notification n = new Notification();
            n.setUserId(userId);
            n.setType(type);
            n.setTitle(title);
            n.setMessage(message);
            n.setReferenceId(referenceId);
            notificationRepository.save(n);
        } catch (Exception ex) {
            log.error("Failed to persist notification for user {}: {}", userId, ex.getMessage(), ex);
        }
    }
}
