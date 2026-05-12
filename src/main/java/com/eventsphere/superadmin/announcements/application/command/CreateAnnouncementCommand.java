package com.eventsphere.superadmin.announcements.application.command;

import java.time.LocalDate;

public record CreateAnnouncementCommand(
        String message,
        String bannerColor,
        LocalDate expiryDate
) {
}
