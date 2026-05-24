package com.eventsphere.attendee.tickets.repository;

import com.eventsphere.attendee.tickets.entity.AttendeeEventView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Read-only repository for the attendee bounded-context event view.
 */
public interface AttendeeEventViewRepository extends JpaRepository<AttendeeEventView, UUID> {
}
