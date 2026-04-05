package com.eventsphere.identity.repository;

import com.eventsphere.identity.entity.OrganizerProfile;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, UUID> {}
