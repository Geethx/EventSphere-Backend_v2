package com.eventsphere.organizer.ticketing.repository;

import com.eventsphere.organizer.ticketing.entity.Attendee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AttendeeRepository extends JpaRepository<Attendee, UUID> {
    List<Attendee> findByBookingEventId(UUID eventId);
    List<Attendee> findByBookingId(UUID bookingId);
}
