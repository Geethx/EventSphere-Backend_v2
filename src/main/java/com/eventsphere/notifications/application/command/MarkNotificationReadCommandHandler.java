package com.eventsphere.notifications.application.command;

import com.eventsphere.notifications.entity.Notification;
import com.eventsphere.notifications.repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Command: Marks a single notification as read for the authenticated user.
 */
@Service
public class MarkNotificationReadCommandHandler {

    private final NotificationRepository notificationRepository;

    public MarkNotificationReadCommandHandler(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void handle(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Notification not found"));

        if (!notification.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have access to this notification");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }
}
