package com.eventsphere.identity.repository;

import com.eventsphere.identity.entity.AttendeeProfile;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendeeProfileRepository extends JpaRepository<AttendeeProfile, UUID> {
    java.util.Optional<AttendeeProfile> findByUserId(UUID userId);
}
