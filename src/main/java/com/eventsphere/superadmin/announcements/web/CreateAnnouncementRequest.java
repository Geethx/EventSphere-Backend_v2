package com.eventsphere.superadmin.announcements.web;

import java.time.LocalDate;

public record CreateAnnouncementRequest(
    String message,
    String bannerColor,
    LocalDate expiryDate
) {}
