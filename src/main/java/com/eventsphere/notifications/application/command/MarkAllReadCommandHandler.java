package com.eventsphere.notifications.application.command;

import com.eventsphere.notifications.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CQRS Command: Marks all unread notifications as read for the authenticated user.
 */
@Service
public class MarkAllReadCommandHandler {

    private final NotificationRepository notificationRepository;

    public MarkAllReadCommandHandler(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void handle(UUID userId) {
        notificationRepository.markAllReadForUser(userId);
    }
}
