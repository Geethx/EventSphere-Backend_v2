package com.eventsphere.superadmin.announcements.application.query;

import com.eventsphere.superadmin.announcements.entity.Announcement;
import com.eventsphere.superadmin.announcements.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetAnnouncementsQueryHandler {

    private final AnnouncementRepository announcementRepository;

    public GetAnnouncementsQueryHandler(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    @Transactional(readOnly = true)
    public List<Announcement> handle() {
        return announcementRepository.findByActiveTrueOrderByCreatedAtDesc();
    }
}
