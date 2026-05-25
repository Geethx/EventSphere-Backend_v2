package com.eventsphere.notifications.application.query;

import com.eventsphere.notifications.dto.NotificationDto;
import com.eventsphere.notifications.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CQRS Query: Returns paginated in-app notifications for the authenticated user.
 */
@Service
public class GetNotificationsQueryHandler {

    private final NotificationRepository notificationRepository;

    public GetNotificationsQueryHandler(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> handle(UUID userId, Pageable pageable) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(n -> new NotificationDto(
                        n.getId(),
                        n.getTitle(),
                        n.getMessage(),
                        n.getType(),
                        n.getReferenceId(),
                        n.isRead(),
                        n.getCreatedAt()));
    }
}
