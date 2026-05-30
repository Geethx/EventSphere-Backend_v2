package com.eventsphere.notifications.service;

import com.eventsphere.notifications.entity.Notification;
import com.eventsphere.notifications.entity.NotificationType;
import com.eventsphere.notifications.repository.NotificationRepository;
import com.eventsphere.notifications.dto.NotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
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
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(NotificationRepository notificationRepository, SimpMessagingTemplate messagingTemplate) {
        this.notificationRepository = notificationRepository;
        this.messagingTemplate = messagingTemplate;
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
            Notification saved = notificationRepository.save(n);
            
            // Push via STOMP WebSocket
            NotificationDto dto = new NotificationDto(
                    saved.getId(),
                    saved.getTitle(),
                    saved.getMessage(),
                    saved.getType(),
                    saved.getReferenceId(),
                    saved.isRead(),
                    saved.getCreatedAt()
            );
            messagingTemplate.convertAndSend("/topic/notifications/" + userId, dto);
        } catch (Exception ex) {
            log.error("Failed to persist notification for user {}: {}", userId, ex.getMessage(), ex);
        }
    }
}
