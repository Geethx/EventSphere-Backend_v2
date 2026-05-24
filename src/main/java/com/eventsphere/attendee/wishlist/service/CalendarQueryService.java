package com.eventsphere.attendee.wishlist.service;

import com.eventsphere.attendee.wishlist.dto.CalendarResponse;
import com.eventsphere.attendee.tickets.repository.AttendeeBookingViewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only service that returns the user's purchased tickets formatted for calendar UI sync.
 */
@Service
@Transactional(readOnly = true)
public class CalendarQueryService {

    private final AttendeeBookingViewRepository bookingRepo;

    public CalendarQueryService(AttendeeBookingViewRepository bookingRepo) {
        this.bookingRepo = bookingRepo;
    }

    /**
     * Returns all active bookings for the user, shaped for a Calendar UI (FullCalendar, iCal).
     * Excludes REVOKED and CANCELLED bookings.
     */
    public List<CalendarResponse> getCalendarEvents(UUID userId) {
        return bookingRepo.findAllActiveByUserId(userId)
                .stream()
                .map(CalendarResponse::from)
                .toList();
    }
}
