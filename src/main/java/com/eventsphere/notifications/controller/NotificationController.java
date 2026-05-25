package com.eventsphere.notifications.controller;

import com.eventsphere.notifications.application.command.MarkAllReadCommandHandler;
import com.eventsphere.notifications.application.command.MarkNotificationReadCommandHandler;
import com.eventsphere.notifications.application.query.GetNotificationsQueryHandler;
import com.eventsphere.notifications.dto.NotificationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * In-app notification endpoints for all authenticated users.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final GetNotificationsQueryHandler getNotificationsQueryHandler;
    private final MarkNotificationReadCommandHandler markReadCommandHandler;
    private final MarkAllReadCommandHandler markAllReadCommandHandler;

    public NotificationController(
            GetNotificationsQueryHandler getNotificationsQueryHandler,
            MarkNotificationReadCommandHandler markReadCommandHandler,
            MarkAllReadCommandHandler markAllReadCommandHandler) {
        this.getNotificationsQueryHandler = getNotificationsQueryHandler;
        this.markReadCommandHandler = markReadCommandHandler;
        this.markAllReadCommandHandler = markAllReadCommandHandler;
    }

    /**
     * GET /api/v1/notifications
     * Returns paginated notifications for the authenticated user, newest first.
     */
    @GetMapping
    public ResponseEntity<Page<NotificationDto>> getNotifications(
            JwtAuthenticationToken token,
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = UUID.fromString(token.getName());
        return ResponseEntity.ok(getNotificationsQueryHandler.handle(userId, pageable));
    }

    /**
     * PATCH /api/v1/notifications/{notificationId}/read
     * Marks a specific notification as read.
     */
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markRead(
            @PathVariable UUID notificationId,
            JwtAuthenticationToken token) {
        UUID userId = UUID.fromString(token.getName());
        markReadCommandHandler.handle(notificationId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/v1/notifications/read-all
     * Marks all unread notifications as read for the authenticated user.
     */
    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllRead(JwtAuthenticationToken token) {
        UUID userId = UUID.fromString(token.getName());
        markAllReadCommandHandler.handle(userId);
        return ResponseEntity.noContent().build();
    }
}
