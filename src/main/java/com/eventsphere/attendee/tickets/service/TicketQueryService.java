package com.eventsphere.attendee.tickets.service;

import com.eventsphere.attendee.tickets.dto.MyTicketResponse;
import com.eventsphere.attendee.tickets.repository.AttendeeBookingViewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for the attendee's tickets (CQRS query side).
 * Separates Upcoming vs. Past tickets.
 */
@Service
@Transactional(readOnly = true)
public class TicketQueryService {

    private final AttendeeBookingViewRepository bookingRepo;

    public TicketQueryService(AttendeeBookingViewRepository bookingRepo) {
        this.bookingRepo = bookingRepo;
    }

    /**
     * Returns upcoming tickets: events whose date is >= now and status is not REVOKED/CANCELLED.
     */
    public List<MyTicketResponse> getUpcomingTickets(UUID userId) {
        return bookingRepo.findUpcomingByUserId(userId, LocalDateTime.now())
                .stream()
                .map(MyTicketResponse::from)
                .toList();
    }

    /**
     * Returns past tickets: events whose date is < now.
     */
    public List<MyTicketResponse> getPastTickets(UUID userId) {
        return bookingRepo.findPastByUserId(userId, LocalDateTime.now())
                .stream()
                .map(MyTicketResponse::from)
                .toList();
    }
}
