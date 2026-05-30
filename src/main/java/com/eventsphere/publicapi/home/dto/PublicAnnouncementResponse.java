package com.eventsphere.publicapi.home.dto;

import com.eventsphere.superadmin.announcements.entity.Announcement;

import java.util.UUID;

public record PublicAnnouncementResponse(
        UUID id,
        String message,
        String bannerColor
) {
    public static PublicAnnouncementResponse from(Announcement announcement) {
        return new PublicAnnouncementResponse(
                announcement.getId(),
                announcement.getMessage(),
                announcement.getBannerColor()
        );
    }
}
