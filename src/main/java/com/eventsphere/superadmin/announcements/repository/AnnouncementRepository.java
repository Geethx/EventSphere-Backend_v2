package com.eventsphere.superadmin.announcements.repository;

import com.eventsphere.superadmin.announcements.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AnnouncementRepository extends JpaRepository<Announcement, UUID> {

    List<Announcement> findByActiveTrueOrderByCreatedAtDesc();

    List<Announcement> findByActiveTrueAndExpiryDateGreaterThanEqualOrderByCreatedAtDesc(java.time.LocalDate date);
}
