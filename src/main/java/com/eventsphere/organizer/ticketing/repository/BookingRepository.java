package com.eventsphere.organizer.ticketing.repository;

import com.eventsphere.organizer.ticketing.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    java.util.List<Booking> findByEventId(UUID eventId);
    java.util.Optional<Booking> findByIdAndEventId(UUID id, UUID eventId);
    java.util.List<Booking> findByEventIdOrderByCreatedAtDesc(UUID eventId);
}
