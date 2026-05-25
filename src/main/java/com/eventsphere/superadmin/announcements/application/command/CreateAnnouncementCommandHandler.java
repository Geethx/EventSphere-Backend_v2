package com.eventsphere.superadmin.announcements.application.command;

import com.eventsphere.superadmin.announcements.entity.Announcement;
import com.eventsphere.superadmin.announcements.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateAnnouncementCommandHandler {

    private final AnnouncementRepository announcementRepository;

    public CreateAnnouncementCommandHandler(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    @Transactional
    public Announcement handle(CreateAnnouncementCommand command) {
        announcementRepository.findByActiveTrueOrderByCreatedAtDesc().stream()
                .filter(a -> a.getBannerColor().equals(command.bannerColor()))
                .forEach(a -> a.setActive(false));

        Announcement a = new Announcement();
        a.setMessage(command.message());
        a.setBannerColor(command.bannerColor());
        a.setExpiryDate(command.expiryDate());
        return announcementRepository.save(a);
    }
}
