package com.eventsphere.organizer.ticketing.repository;

import com.eventsphere.organizer.ticketing.entity.PromoCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PromoCodeRepository extends JpaRepository<PromoCode, UUID> {
    java.util.Optional<PromoCode> findByCode(String code);
    java.util.List<PromoCode> findByEventId(UUID eventId);
    boolean existsByCode(String code);
}
